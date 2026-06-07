package br.com.agroalert.controller;

import br.com.agroalert.dto.ApiResponse;
import br.com.agroalert.dto.RegraAlertaDTO;
import br.com.agroalert.exception.ResourceNotFoundException;
import br.com.agroalert.model.RegraAlerta;
import br.com.agroalert.repository.RegraAlertaRepository;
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

@RestController
@RequestMapping("/regras-alerta")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Regras de Alerta", description = "Configuração de regras para geração automática de alertas")
public class RegraAlertaController {

    private final RegraAlertaRepository regraAlertaRepository;

    @GetMapping
    @Operation(summary = "Listar todas as regras de alerta")
    public ResponseEntity<ApiResponse<Page<RegraAlertaDTO>>> listarTodas(
            @PageableDefault(size = 20) Pageable pageable) {
        Page<RegraAlertaDTO> page = regraAlertaRepository.findAll(pageable).map(this::toDTO);
        return ResponseEntity.ok(ApiResponse.ok(page));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RegraAlertaDTO>> buscarPorId(@PathVariable Long id) {
        RegraAlerta regra = regraAlertaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Regra", id));
        return ResponseEntity.ok(ApiResponse.ok(toDTO(regra)));
    }

    @PostMapping
    @Operation(summary = "Criar nova regra de alerta",
               description = "Exemplo de condição: 'temperatura > 40' ou 'umidade < 20'")
    public ResponseEntity<ApiResponse<RegraAlertaDTO>> criar(@Valid @RequestBody RegraAlertaDTO dto) {
        RegraAlerta regra = RegraAlerta.builder()
                .nome(dto.getNome())
                .condicao(dto.getCondicao())
                .nivelRisco(dto.getNivelRisco())
                .mensagemPadrao(dto.getMensagemPadrao())
                .build();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Regra criada", toDTO(regraAlertaRepository.save(regra))));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<RegraAlertaDTO>> atualizar(
            @PathVariable Long id, @Valid @RequestBody RegraAlertaDTO dto) {
        RegraAlerta regra = regraAlertaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Regra", id));
        regra.setNome(dto.getNome());
        regra.setCondicao(dto.getCondicao());
        regra.setNivelRisco(dto.getNivelRisco());
        regra.setMensagemPadrao(dto.getMensagemPadrao());
        return ResponseEntity.ok(ApiResponse.ok(toDTO(regraAlertaRepository.save(regra))));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> excluir(@PathVariable Long id) {
        regraAlertaRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.ok("Regra excluída", null));
    }

    private RegraAlertaDTO toDTO(RegraAlerta r) {
        return RegraAlertaDTO.builder()
                .id(r.getId())
                .nome(r.getNome())
                .condicao(r.getCondicao())
                .nivelRisco(r.getNivelRisco())
                .mensagemPadrao(r.getMensagemPadrao())
                .build();
    }
}
