package br.com.agroalert.controller;

import br.com.agroalert.dto.ApiResponse;
import br.com.agroalert.model.Agricultor;
import br.com.agroalert.service.InpeClient;
import br.com.agroalert.service.SpringAiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ia")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Inteligência Artificial", description = "Funcionalidades de IA: RAG, análise e MCP")
public class AiController {

    private final SpringAiService springAiService;
    private final InpeClient inpeClient;

    @PostMapping("/consultar")
    @Operation(summary = "Consultar assistente agrícola com IA (RAG)",
            description = """
                   Usa RAG (Retrieval-Augmented Generation) para buscar alertas relevantes 
                   do agricultor e responder sua pergunta de forma contextualizada com IA.
                   """)
    public ResponseEntity<ApiResponse<String>> consultar(
            @AuthenticationPrincipal Agricultor agricultor,
            @RequestParam String query) {
        String resposta = springAiService.consultarComIA(agricultor.getId(), query);
        return ResponseEntity.ok(ApiResponse.ok("Resposta da IA (RAG)", resposta));
    }

    @PostMapping("/analisar-mcp")
    @Operation(summary = "Análise integrada com dados do INPE (MCP)",
            description = """
                   Model Context Protocol: combina dados climáticos do INPE com dados locais
                   e usa IA para gerar uma análise integrada e recomendações para os próximos dias.
                   """)
    public ResponseEntity<ApiResponse<String>> analisarComMCP(
            @RequestParam String municipio,
            @RequestParam String dadosLocais,
            @RequestParam(defaultValue = "soja") String cultura) {

        // Buscar dados externos do INPE
        String dadosInpe = inpeClient.getPrevisaoPorMunicipio(municipio);

        // IA combina ambos os contextos (MCP pattern)
        String analise = springAiService.analisarComContextoExterno(dadosInpe, dadosLocais, cultura);
        return ResponseEntity.ok(ApiResponse.ok("Análise MCP concluída", analise));
    }

    @GetMapping("/previsao-inpe/{municipio}")
    @Operation(summary = "Buscar previsão climática do INPE via OpenFeign")
    public ResponseEntity<ApiResponse<String>> previsaoInpe(@PathVariable String municipio) {
        String previsao = inpeClient.getPrevisaoPorMunicipio(municipio);
        return ResponseEntity.ok(ApiResponse.ok("Previsão INPE", previsao));
    }
}