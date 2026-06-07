package br.com.agroalert.service;

import br.com.agroalert.dto.DadoClimaticoDTO;
import br.com.agroalert.exception.ResourceNotFoundException;
import br.com.agroalert.model.DadoClimatico;
import br.com.agroalert.model.Propriedade;
import br.com.agroalert.model.RegraAlerta;
import br.com.agroalert.repository.DadoClimaticoRepository;
import br.com.agroalert.repository.PropriedadeRepository;
import br.com.agroalert.repository.RegraAlertaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DadoClimaticoService {

    private final DadoClimaticoRepository dadoClimaticoRepository;
    private final PropriedadeRepository propriedadeRepository;
    private final RegraAlertaRepository regraAlertaRepository;
    private final AlertaService alertaService;

    public Page<DadoClimaticoDTO> listarPorPropriedade(Long propriedadeId, Pageable pageable) {
        return dadoClimaticoRepository.findByPropriedadeId(propriedadeId, pageable)
                .map(this::toDTO);
    }

    public DadoClimaticoDTO buscarUltimo(Long propriedadeId) {
        return dadoClimaticoRepository
                .findTopByPropriedadeIdOrderByDtColetaDesc(propriedadeId)
                .map(this::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Nenhum dado climático encontrado para a propriedade " + propriedadeId));
    }

    @Transactional
    public DadoClimaticoDTO registrar(Long propriedadeId, DadoClimaticoDTO dto) {
        Propriedade propriedade = propriedadeRepository.findById(propriedadeId)
                .orElseThrow(() -> new ResourceNotFoundException("Propriedade", propriedadeId));

        DadoClimatico dado = DadoClimatico.builder()
                .propriedade(propriedade)
                .temperatura(dto.getTemperatura())
                .umidade(dto.getUmidade())
                .precipitacao(dto.getPrecipitacao())
                .velocidadeVento(dto.getVelocidadeVento())
                .dtColeta(dto.getDtColeta() != null ? dto.getDtColeta() : LocalDateTime.now())
                .build();

        DadoClimatico salvo = dadoClimaticoRepository.save(dado);

        // Avaliar regras de alerta automaticamente
        avaliarRegras(salvo, propriedade);

        return toDTO(salvo);
    }

    /**
     * Avalia as regras de alerta configuradas e gera alertas automaticamente
     * quando as condições climáticas atingem limiares críticos.
     */
    private void avaliarRegras(DadoClimatico dado, Propriedade propriedade) {
        List<RegraAlerta> regras = regraAlertaRepository.findAll();

        for (RegraAlerta regra : regras) {
            try {
                if (avaliarCondicao(regra.getCondicao(), dado)) {
                    log.info("Regra '{}' ativada para propriedade {}. Gerando alerta...",
                            regra.getNome(), propriedade.getId());
                    gerarAlerta(propriedade, regra, dado);
                }
            } catch (Exception e) {
                log.error("Erro ao avaliar regra '{}': {}", regra.getNome(), e.getMessage());
            }
        }
    }

    /**
     * Avalia uma condição simples do tipo: "temperatura > 40"
     * Suporta operadores: >, <, >=, <=, ==
     */
    private boolean avaliarCondicao(String condicao, DadoClimatico dado) {
        String[] partes = condicao.trim().split("\\s+");
        if (partes.length != 3) return false;

        String campo = partes[0].toLowerCase();
        String operador = partes[1];
        double limiar = Double.parseDouble(partes[2]);

        Double valorCampo = getValorCampo(campo, dado);
        if (valorCampo == null) return false;

        return switch (operador) {
            case ">"  -> valorCampo > limiar;
            case ">=" -> valorCampo >= limiar;
            case "<"  -> valorCampo < limiar;
            case "<=" -> valorCampo <= limiar;
            case "==" -> valorCampo.equals(limiar);
            default   -> false;
        };
    }

    private Double getValorCampo(String campo, DadoClimatico dado) {
        return switch (campo) {
            case "temperatura"      -> toDouble(dado.getTemperatura());
            case "umidade"          -> toDouble(dado.getUmidade());
            case "precipitacao"     -> toDouble(dado.getPrecipitacao());
            case "velocidade_vento" -> toDouble(dado.getVelocidadeVento());
            default -> null;
        };
    }

    private Double toDouble(BigDecimal value) {
        return value != null ? value.doubleValue() : null;
    }

    private void gerarAlerta(Propriedade propriedade, RegraAlerta regra, DadoClimatico dado) {
        var alertaDTO = br.com.agroalert.dto.AlertaDTO.builder()
                .tipoAlerta(regra.getNome())
                .nivelRisco(regra.getNivelRisco())
                .descricao(regra.getMensagemPadrao() +
                        String.format(" | Dados: temp=%.1f°C, umid=%.1f%%, chuva=%.1fmm",
                                toDouble(dado.getTemperatura()),
                                toDouble(dado.getUmidade()),
                                toDouble(dado.getPrecipitacao())))
                .build();

        alertaService.criar(propriedade.getId(), alertaDTO);
    }

    public DadoClimaticoDTO toDTO(DadoClimatico d) {
        return DadoClimaticoDTO.builder()
                .id(d.getId())
                .propriedadeId(d.getPropriedade().getId())
                .propriedadeNome(d.getPropriedade().getNome())
                .temperatura(d.getTemperatura())
                .umidade(d.getUmidade())
                .precipitacao(d.getPrecipitacao())
                .velocidadeVento(d.getVelocidadeVento())
                .dtColeta(d.getDtColeta())
                .build();
    }
}
