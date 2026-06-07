package br.com.agroalert.service;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        name = "inpe-client",
        url = "${inpe.api.base-url}",
        fallback = InpeClientFallback.class,
        qualifiers = "inpeClientPrimary"
)
public interface InpeClient {

    @GetMapping("/tempo/{municipio}/7")
    String getPrevisaoPorMunicipio(@RequestParam("municipio") String municipio);

    @GetMapping("/clima")
    String getClimaAtual(
            @RequestParam("lat") double lat,
            @RequestParam("lon") double lon);
}