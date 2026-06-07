package br.com.agroalert.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class InpeClientFallback implements InpeClient {

    @Override
    public String getPrevisaoPorMunicipio(String municipio) {
        log.warn("Fallback INPE ativado para município: {}", municipio);
        return """
                {
                  "municipio": "%s",
                  "fonte": "MOCK - API INPE indisponível",
                  "previsao": [
                    {"dia": "1", "temp_max": 32, "temp_min": 18, "chuva": "Possível", "umidade": 70},
                    {"dia": "2", "temp_max": 30, "temp_min": 20, "chuva": "Fraca", "umidade": 75},
                    {"dia": "3", "temp_max": 28, "temp_min": 17, "chuva": "Sem chuva", "umidade": 60}
                  ]
                }
                """.formatted(municipio);
    }

    @Override
    public String getClimaAtual(double lat, double lon) {
        log.warn("Fallback INPE ativado para coordenadas: {}, {}", lat, lon);
        return """
                {
                  "lat": %s, "lon": %s,
                  "fonte": "MOCK - API INPE indisponível",
                  "temperatura": 26.5,
                  "umidade": 68,
                  "velocidade_vento": 12.3
                }
                """.formatted(lat, lon);
    }
}