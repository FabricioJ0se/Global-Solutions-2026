package br.com.agroalert.service;

import br.com.agroalert.dto.DadoClimaticoDTO;
import br.com.agroalert.dto.NasaPowerResponse;
import br.com.agroalert.exception.ResourceNotFoundException;
import br.com.agroalert.model.Propriedade;
import br.com.agroalert.repository.PropriedadeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Coleta automaticamente o clima REAL da propriedade a partir da sua coordenada (lat/lon),
 * consumindo a NASA POWER API. O dado coletado é registrado via DadoClimaticoService,
 * que dispara a avaliação de regras -> alertas -> RabbitMQ.
 *
 * <p>Disponível de duas formas: sob demanda (endpoint) e via job agendado.</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ColetaClimaticaService {

    private final NasaPowerClient nasaPowerClient;
    private final PropriedadeRepository propriedadeRepository;
    private final DadoClimaticoService dadoClimaticoService;

    private static final String PARAMETROS = "T2M,RH2M,PRECTOTCORR,WS10M";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final double FILL = -900.0; // NASA usa -999 como valor ausente

    /** Coleta o clima para uma propriedade específica (uso pelo endpoint manual). */
    public DadoClimaticoDTO coletarParaPropriedade(Long propriedadeId) {
        Propriedade prop = propriedadeRepository.findById(propriedadeId)
                .orElseThrow(() -> new ResourceNotFoundException("Propriedade", propriedadeId));
        return coletar(prop);
    }

    /** Coleta o clima para TODAS as propriedades (uso pelo job agendado). */
    public int coletarParaTodas() {
        List<Propriedade> propriedades = propriedadeRepository.findAll();
        int sucesso = 0;
        for (Propriedade p : propriedades) {
            try {
                coletar(p);
                sucesso++;
            } catch (Exception e) {
                log.warn("[NASA] Falha ao coletar clima da propriedade {}: {}", p.getId(), e.getMessage());
            }
        }
        return sucesso;
    }

    private DadoClimaticoDTO coletar(Propriedade prop) {
        LocalDate hoje = LocalDate.now();
        // A NASA POWER tem ~2-3 dias de defasagem. Pedimos uma janela que ja foi processada
        // (recuando o 'end') e pegamos o valor mais recente valido dentro dela.
        String inicio = hoje.minusDays(9).format(FMT);
        String fim = hoje.minusDays(2).format(FMT);

        NasaPowerResponse resp = nasaPowerClient.getDadosDiarios(
                PARAMETROS, "AG",
                prop.getLat().doubleValue(), prop.getLon().doubleValue(),
                inicio, fim, "JSON");

        DadoClimaticoDTO dto = new DadoClimaticoDTO();
        dto.setPropriedadeId(prop.getId());
        dto.setTemperatura(valorMaisRecente(resp, "T2M"));
        dto.setUmidade(valorMaisRecente(resp, "RH2M"));
        dto.setPrecipitacao(valorMaisRecente(resp, "PRECTOTCORR"));
        // WS10M vem em m/s; as regras usam km/h -> converte (x3,6)
        dto.setVelocidadeVento(valorMaisRecente(resp, "WS10M")
                .multiply(BigDecimal.valueOf(3.6)).setScale(1, RoundingMode.HALF_UP));
        dto.setDtColeta(LocalDateTime.now());

        log.info("[NASA] Clima coletado para propriedade {} (lat={}, lon={}): "
                        + "temp={}C, umid={}%, precip={}mm, vento={}km/h",
                prop.getId(), prop.getLat(), prop.getLon(),
                dto.getTemperatura(), dto.getUmidade(), dto.getPrecipitacao(), dto.getVelocidadeVento());

        // registra -> avalia regras -> gera alertas -> publica no RabbitMQ
        return dadoClimaticoService.registrar(prop.getId(), dto);
    }

    /** Pega o valor mais recente (maior data) e válido (ignora o fill -999) de um parâmetro. */
    private BigDecimal valorMaisRecente(NasaPowerResponse resp, String parametro) {
        if (resp == null || resp.getProperties() == null || resp.getProperties().getParameter() == null) {
            return BigDecimal.ZERO;
        }
        Map<String, Double> serie = resp.getProperties().getParameter().get(parametro);
        if (serie == null || serie.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return serie.entrySet().stream()
                .filter(e -> e.getValue() != null && e.getValue() > FILL)
                .max(Map.Entry.comparingByKey()) // "YYYYMMDD" ordena cronologicamente
                .map(e -> BigDecimal.valueOf(e.getValue()).setScale(1, RoundingMode.HALF_UP))
                .orElse(BigDecimal.ZERO);
    }

    // ===================== JOB AGENDADO =====================

    /**
     * Coleta automática periódica para todas as propriedades.
     * Intervalo configurável em nasa.power.coleta-intervalo-ms (padrão 1h).
     */
    @Scheduled(
            initialDelayString = "${nasa.power.coleta-delay-inicial-ms:60000}",
            fixedRateString = "${nasa.power.coleta-intervalo-ms:3600000}"
    )
    public void coletaAgendada() {
        log.info("[NASA] Coleta climática agendada iniciada...");
        int n = coletarParaTodas();
        log.info("[NASA] Coleta climática agendada concluída: {} propriedade(s) processada(s).", n);
    }
}