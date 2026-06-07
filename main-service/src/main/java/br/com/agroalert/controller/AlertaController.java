package br.com.agroalert.controller;

import br.com.agroalert.dto.AlertaDTO;
import br.com.agroalert.dto.ApiResponse;
import br.com.agroalert.model.Agricultor;
import br.com.agroalert.service.AlertaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/alertas")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Alertas", description = "Gestão de alertas climáticos")
public class AlertaController {

    private final AlertaService alertaService;

    @GetMapping("/propriedade/{propriedadeId}")
    @Operation(summary = "Listar alertas de uma propriedade (com cache)")
    public ResponseEntity<ApiResponse<Page<AlertaDTO>>> listarPorPropriedade(
            @PathVariable Long propriedadeId,
            @PageableDefault(size = 20, sort = "dtGeracao") Pageable pageable) {
        Page<AlertaDTO> page = alertaService.listarPorPropriedade(propriedadeId, pageable)
                .map(this::addLinks);
        return ResponseEntity.ok(ApiResponse.ok(page));
    }

    @GetMapping("/meus")
    @Operation(summary = "Listar todos os alertas do agricultor autenticado (com cache)")
    public ResponseEntity<ApiResponse<Page<AlertaDTO>>> listarPorAgricultor(
            @AuthenticationPrincipal Agricultor agricultor,
            @PageableDefault(size = 20, sort = "dtGeracao") Pageable pageable) {
        Page<AlertaDTO> page = alertaService.listarPorAgricultor(agricultor.getId(), pageable)
                .map(this::addLinks);
        return ResponseEntity.ok(ApiResponse.ok(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar alerta por ID")
    public ResponseEntity<ApiResponse<AlertaDTO>> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(addLinks(alertaService.buscarPorId(id))));
    }

    @PostMapping("/propriedade/{propriedadeId}")
    @Operation(summary = "Criar alerta manualmente")
    public ResponseEntity<ApiResponse<AlertaDTO>> criar(
            @PathVariable Long propriedadeId,
            @Valid @RequestBody AlertaDTO dto) {
        AlertaDTO criado = addLinks(alertaService.criar(propriedadeId, dto));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Alerta criado com sucesso", criado));
    }

    @PatchMapping("/{id}/lido")
    @Operation(summary = "Marcar alerta como lido")
    public ResponseEntity<ApiResponse<AlertaDTO>> marcarComoLido(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Alerta marcado como lido",
                addLinks(alertaService.marcarComoLido(id))));
    }

    @PatchMapping("/propriedade/{propriedadeId}/lidos")
    @Operation(summary = "Marcar todos os alertas de uma propriedade como lidos")
    public ResponseEntity<ApiResponse<Integer>> marcarTodosComoLido(@PathVariable Long propriedadeId) {
        int count = alertaService.marcarTodosComoLido(propriedadeId);
        return ResponseEntity.ok(ApiResponse.ok(count + " alertas marcados como lidos", count));
    }

    private AlertaDTO addLinks(AlertaDTO dto) {
        dto.add(linkTo(methodOn(AlertaController.class).buscarPorId(dto.getId())).withSelfRel());
        dto.add(linkTo(methodOn(AlertaController.class)
                .marcarComoLido(dto.getId())).withRel("marcar-lido"));
        dto.add(linkTo(methodOn(PropriedadeController.class)
                .buscarPorId(dto.getPropriedadeId())).withRel("propriedade"));
        return dto;
    }
}
