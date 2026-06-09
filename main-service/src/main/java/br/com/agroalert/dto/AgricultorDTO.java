package br.com.agroalert.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.hateoas.RepresentationModel;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AgricultorDTO extends RepresentationModel<AgricultorDTO> {

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "Nome é obrigatório")
    @Size(max = 100)
    @Schema(example = "Maria Campos")
    private String nome;

    @NotBlank @Email
    @Schema(example = "maria@fazenda.com.br")
    private String email;

    @Size(max = 20)
    @Schema(example = "11999990001")
    private String telefone;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime dtCadastro;
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Integer totalPropriedades;
}