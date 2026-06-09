package br.com.agroalert.service;

import br.com.agroalert.dto.NasaPowerResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Cliente para a NASA POWER API — dados meteorológicos por coordenada (gratuita, sem chave).
 * Doc: https://power.larc.nasa.gov/docs/services/api/temporal/daily/
 */
@FeignClient(
        name = "nasa-power",
        url = "${nasa.power.base-url}",
        fallback = NasaPowerClientFallback.class
)
public interface NasaPowerClient {

    @GetMapping("/api/temporal/daily/point")
    NasaPowerResponse getDadosDiarios(
            @RequestParam("parameters") String parameters,
            @RequestParam("community") String community,
            @RequestParam("latitude") double latitude,
            @RequestParam("longitude") double longitude,
            @RequestParam("start") String start,
            @RequestParam("end") String end,
            @RequestParam("format") String format
    );
}