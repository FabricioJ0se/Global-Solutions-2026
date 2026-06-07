package br.com.agroalert.controller;

import br.com.agroalert.dto.AgricultorDTO;
import br.com.agroalert.dto.ApiResponse;
import br.com.agroalert.model.Agricultor;
import br.com.agroalert.service.AgricultorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/agricultores")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Agricultores", description = "Gestão de agricultores")
public class AgricultorController {

    private final AgricultorService agricultorService;

    @GetMapping
    @Operation(summary = "Listar todos os agricultores (paginado)")
    public ResponseEntity<ApiResponse<Page<AgricultorDTO>>> listarTodos(
            @PageableDefault(size = 20, sort = "nome") Pageable pageable) {
        Page<AgricultorDTO> page = agricultorService.listarTodos(pageable)
                .map(this::addLinks);
        return ResponseEntity.ok(ApiResponse.ok(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar agricultor por ID")
    public ResponseEntity<ApiResponse<AgricultorDTO>> buscarPorId(@PathVariable Long id) {
        AgricultorDTO dto = addLinks(agricultorService.buscarPorId(id));
        return ResponseEntity.ok(ApiResponse.ok(dto));
    }

    @GetMapping("/me")
    @Operation(summary = "Dados do agricultor autenticado")
    public ResponseEntity<ApiResponse<AgricultorDTO>> meuPerfil(
            @AuthenticationPrincipal Agricultor agricultor) {
        AgricultorDTO dto = addLinks(agricultorService.buscarPorId(agricultor.getId()));
        return ResponseEntity.ok(ApiResponse.ok(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar agricultor")
    public ResponseEntity<ApiResponse<AgricultorDTO>> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody AgricultorDTO dto) {
        AgricultorDTO atualizado = addLinks(agricultorService.atualizar(id, dto));
        return ResponseEntity.ok(ApiResponse.ok("Agricultor atualizado", atualizado));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Desativar agricultor")
    public ResponseEntity<ApiResponse<Void>> desativar(@PathVariable Long id) {
        agricultorService.desativar(id);
        return ResponseEntity.ok(ApiResponse.ok("Agricultor desativado com sucesso", null));
    }

    private AgricultorDTO addLinks(AgricultorDTO dto) {
        dto.add(linkTo(methodOn(AgricultorController.class).buscarPorId(dto.getId())).withSelfRel());
        dto.add(linkTo(methodOn(PropriedadeController.class)
                .listarPorAgricultor(dto.getId(), null)).withRel("propriedades"));
        dto.add(linkTo(methodOn(AlertaController.class)
                .listarPorAgricultor(null, null)).withRel("alertas"));
        return dto;
    }
}