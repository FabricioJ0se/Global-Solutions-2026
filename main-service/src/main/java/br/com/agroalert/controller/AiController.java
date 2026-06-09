package br.com.agroalert.controller;

import br.com.agroalert.dto.ApiResponse;
import br.com.agroalert.model.Agricultor;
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
@Tag(name = "Inteligência Artificial", description = "Funcionalidades de IA com Spring AI: RAG e Tooling")
public class AiController {

    private final SpringAiService springAiService;

    @PostMapping("/consultar")
    @Operation(summary = "Consultar assistente agrícola com IA (RAG + Tooling)",
            description = "Usa RAG para buscar conhecimento relevante e Tooling (function calling) "
                    + "para consultar dados reais da propriedade, respondendo de forma contextualizada.")
    public ResponseEntity<ApiResponse<String>> consultar(
            @AuthenticationPrincipal Agricultor agricultor,
            @RequestParam String query) {
        String resposta = springAiService.consultarComIA(agricultor.getId(), query);
        return ResponseEntity.ok(ApiResponse.ok("Resposta da IA (RAG + Tooling)", resposta));
    }
}