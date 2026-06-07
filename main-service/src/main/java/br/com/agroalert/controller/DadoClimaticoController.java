package br.com.agroalert.controller;

import br.com.agroalert.dto.ApiResponse;
import br.com.agroalert.dto.DadoClimaticoDTO;
import br.com.agroalert.service.DadoClimaticoService;
import br.com.agroalert.service.SpringAiService;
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
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/dados-climaticos")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Dados Climáticos", description = "Registro e consulta de dados climáticos")
public class DadoClimaticoController {

    private final DadoClimaticoService dadoClimaticoService;
    private final SpringAiService springAiService;

    @GetMapping("/propriedade/{propriedadeId}")
    @Operation(summary = "Listar dados climáticos de uma propriedade (paginado)")
    public ResponseEntity<ApiResponse<Page<DadoClimaticoDTO>>> listarPorPropriedade(
            @PathVariable Long propriedadeId,
            @PageableDefault(size = 50, sort = "dtColeta") Pageable pageable) {
        Page<DadoClimaticoDTO> page = dadoClimaticoService.listarPorPropriedade(propriedadeId, pageable)
                .map(dto -> addLinks(dto, propriedadeId));
        return ResponseEntity.ok(ApiResponse.ok(page));
    }

    @GetMapping("/propriedade/{propriedadeId}/ultimo")
    @Operation(summary = "Buscar último registro climático de uma propriedade")
    public ResponseEntity<ApiResponse<DadoClimaticoDTO>> buscarUltimo(@PathVariable Long propriedadeId) {
        return ResponseEntity.ok(ApiResponse.ok(
                addLinks(dadoClimaticoService.buscarUltimo(propriedadeId), propriedadeId)));
    }

    @PostMapping("/propriedade/{propriedadeId}")
    @Operation(summary = "Registrar novo dado climático",
               description = "Ao registrar, avalia automaticamente regras e gera alertas se necessário")
    public ResponseEntity<ApiResponse<DadoClimaticoDTO>> registrar(
            @PathVariable Long propriedadeId,
            @Valid @RequestBody DadoClimaticoDTO dto) {
        DadoClimaticoDTO criado = addLinks(dadoClimaticoService.registrar(propriedadeId, dto), propriedadeId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Dado climático registrado com sucesso", criado));
    }

    @PostMapping("/propriedade/{propriedadeId}/analisar-ia")
    @Operation(summary = "Analisar dados climáticos com Spring AI",
               description = "Usa IA (GPT) para analisar os dados climáticos e sugerir ações ao agricultor")
    public ResponseEntity<ApiResponse<String>> analisarComIA(
            @PathVariable Long propriedadeId,
            @RequestParam(defaultValue = "genérica") String cultura,
            @Valid @RequestBody DadoClimaticoDTO dto) {
        String analise = springAiService.analisarDadosClimaticos(dto, cultura);
        return ResponseEntity.ok(ApiResponse.ok("Análise gerada pela IA", analise));
    }

    private DadoClimaticoDTO addLinks(DadoClimaticoDTO dto, Long propriedadeId) {
        dto.add(linkTo(methodOn(DadoClimaticoController.class)
                .listarPorPropriedade(propriedadeId, null)).withSelfRel());
        dto.add(linkTo(methodOn(PropriedadeController.class)
                .buscarPorId(propriedadeId)).withRel("propriedade"));
        return dto;
    }
}
