package br.com.agroalert.service;

import br.com.agroalert.dto.AlertaDTO;
import br.com.agroalert.dto.DadoClimaticoDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Ferramentas (Tooling / function calling) do Spring AI.
 *
 * Os métodos anotados com {@link Tool} são oferecidos ao modelo de linguagem, que
 * decide autonomamente quando invocá-los para buscar dados reais e atualizados da
 * plataforma (clima e alertas) antes de gerar uma resposta.
 *
 * Estes MESMOS métodos são expostos como ferramentas MCP pelo servidor MCP
 * (ver {@code AiConfig#agroToolCallbackProvider}), de modo que qualquer cliente
 * MCP externo (ex.: Claude Desktop, MCP Inspector) também pode invocá-los.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AgroAiTools {

    private final DadoClimaticoService dadoClimaticoService;
    private final AlertaService alertaService;

    @Tool(description = "Obtém o último (mais recente) registro climático de uma propriedade rural, "
            + "incluindo temperatura (°C), umidade relativa (%), precipitação (mm) e velocidade do "
            + "vento (km/h). Use quando precisar do clima atual de uma propriedade específica.")
    public String obterUltimoClima(
            @ToolParam(description = "ID numérico da propriedade rural") Long propriedadeId) {
        log.info("[TOOL] obterUltimoClima chamada para propriedade {}", propriedadeId);
        try {
            DadoClimaticoDTO d = dadoClimaticoService.buscarUltimo(propriedadeId);
            return String.format(
                    "Propriedade '%s' (id=%d) | temperatura=%s°C, umidade=%s%%, precipitacao=%smm, "
                            + "vento=%skm/h, coletado em %s",
                    d.getPropriedadeNome(), propriedadeId,
                    d.getTemperatura(), d.getUmidade(), d.getPrecipitacao(),
                    d.getVelocidadeVento(), d.getDtColeta());
        } catch (Exception e) {
            return "Não há registro climático disponível para a propriedade " + propriedadeId + ".";
        }
    }

    @Tool(description = "Lista os alertas climáticos mais recentes de uma propriedade rural, com seu "
            + "nível de risco (BAIXO, MEDIO, ALTO, CRITICO). Use para saber a situação de risco atual "
            + "de uma propriedade específica.")
    public String listarAlertasRecentes(
            @ToolParam(description = "ID numérico da propriedade rural") Long propriedadeId) {
        log.info("[TOOL] listarAlertasRecentes chamada para propriedade {}", propriedadeId);
        List<AlertaDTO> alertas = alertaService
                .listarPorPropriedade(propriedadeId, PageRequest.of(0, 5))
                .getContent();

        if (alertas.isEmpty()) {
            return "Nenhum alerta recente para a propriedade " + propriedadeId + ".";
        }
        return alertas.stream()
                .map(a -> String.format("- [%s] %s: %s (%s)",
                        a.getNivelRisco(), a.getTipoAlerta(), a.getDescricao(), a.getDtGeracao()))
                .collect(Collectors.joining("\n"));
    }
}
