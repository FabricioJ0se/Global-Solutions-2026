package br.com.agroalert.service;

import br.com.agroalert.dto.NasaPowerResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Fallback acionado pelo circuit breaker quando a NASA POWER está indisponível.
 * Retorna valores brandos (clima ameno) para a aplicação degradar graciosamente
 * sem gerar alertas falsos.
 */
@Component
@Slf4j
public class NasaPowerClientFallback implements NasaPowerClient {

    @Override
    public NasaPowerResponse getDadosDiarios(String parameters, String community,
                                             double latitude, double longitude,
                                             String start, String end, String format) {
        log.warn("Fallback NASA POWER ativado para coordenadas {}, {} (API indisponível)", latitude, longitude);

        String hoje = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        Map<String, Map<String, Double>> param = new HashMap<>();
        param.put("T2M", Map.of(hoje, 25.0));          // temperatura amena (°C)
        param.put("RH2M", Map.of(hoje, 65.0));         // umidade (%)
        param.put("PRECTOTCORR", Map.of(hoje, 0.0));   // precipitação (mm)
        param.put("WS10M", Map.of(hoje, 3.0));         // vento (m/s)

        NasaPowerResponse.Properties props = new NasaPowerResponse.Properties();
        props.setParameter(param);
        NasaPowerResponse resp = new NasaPowerResponse();
        resp.setProperties(props);
        return resp;
    }
}