package br.com.agroalert.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.Map;

/**
 * Resposta da NASA POWER API (temporal/daily/point).
 * Estrutura: properties.parameter.{T2M|RH2M|PRECTOTCORR|WS10M} = { "YYYYMMDD": valor }
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class NasaPowerResponse {

    private Properties properties;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Properties {
        /** parâmetro -> (data "YYYYMMDD" -> valor). Valor -999 = ausente (fill). */
        private Map<String, Map<String, Double>> parameter;
    }
}
