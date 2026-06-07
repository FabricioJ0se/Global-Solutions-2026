package br.com.agroalert.controller;

import br.com.agroalert.dto.ApiResponse;
import br.com.agroalert.dto.PropriedadeDTO;
import br.com.agroalert.model.Agricultor;
import br.com.agroalert.service.PropriedadeService;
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
@RequestMapping("/propriedades")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Propriedades", description = "Gestão de propriedades rurais")
public class PropriedadeController {

    private final PropriedadeService propriedadeService;

    @GetMapping("/agricultor/{agricultorId}")
    @Operation(summary = "Listar propriedades de um agricultor")
    public ResponseEntity<ApiResponse<Page<PropriedadeDTO>>> listarPorAgricultor(
            @PathVariable Long agricultorId,
            @PageableDefault(size = 10, sort = "nome") Pageable pageable) {
        Page<PropriedadeDTO> page = propriedadeService.listarPorAgricultor(agricultorId, pageable)
                .map(this::addLinks);
        return ResponseEntity.ok(ApiResponse.ok(page));
    }

    @GetMapping("/minhas")
    @Operation(summary = "Listar minhas propriedades")
    public ResponseEntity<ApiResponse<Page<PropriedadeDTO>>> minhasPropriedades(
            @AuthenticationPrincipal Agricultor agricultor,
            @PageableDefault(size = 10) Pageable pageable) {
        Page<PropriedadeDTO> page = propriedadeService
                .listarPorAgricultor(agricultor.getId(), pageable)
                .map(this::addLinks);
        return ResponseEntity.ok(ApiResponse.ok(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar propriedade por ID")
    public ResponseEntity<ApiResponse<PropriedadeDTO>> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(addLinks(propriedadeService.buscarPorId(id))));
    }

    @PostMapping("/agricultor/{agricultorId}")
    @Operation(summary = "Criar nova propriedade")
    public ResponseEntity<ApiResponse<PropriedadeDTO>> criar(
            @PathVariable Long agricultorId,
            @Valid @RequestBody PropriedadeDTO dto) {
        PropriedadeDTO criada = addLinks(propriedadeService.criar(agricultorId, dto));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Propriedade criada com sucesso", criada));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar propriedade")
    public ResponseEntity<ApiResponse<PropriedadeDTO>> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody PropriedadeDTO dto,
            @AuthenticationPrincipal Agricultor agricultor) {
        PropriedadeDTO atualizada = addLinks(propriedadeService.atualizar(id, dto, agricultor.getId()));
        return ResponseEntity.ok(ApiResponse.ok("Propriedade atualizada", atualizada));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir propriedade")
    public ResponseEntity<ApiResponse<Void>> excluir(
            @PathVariable Long id,
            @AuthenticationPrincipal Agricultor agricultor) {
        propriedadeService.excluir(id, agricultor.getId());
        return ResponseEntity.ok(ApiResponse.ok("Propriedade excluída com sucesso", null));
    }

    private PropriedadeDTO addLinks(PropriedadeDTO dto) {
        dto.add(linkTo(methodOn(PropriedadeController.class).buscarPorId(dto.getId())).withSelfRel());
        dto.add(linkTo(methodOn(DadoClimaticoController.class)
                .listarPorPropriedade(dto.getId(), null)).withRel("dados-climaticos"));
        dto.add(linkTo(methodOn(AlertaController.class)
                .listarPorPropriedade(dto.getId(), null)).withRel("alertas"));
        dto.add(linkTo(methodOn(AgricultorController.class)
                .buscarPorId(dto.getAgricultorId())).withRel("agricultor"));
        return dto;
    }
}
