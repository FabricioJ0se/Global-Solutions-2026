package br.com.agroalert.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.hateoas.RepresentationModel;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AgricultorDTO extends RepresentationModel<AgricultorDTO> {

    private Long id;

    @NotBlank(message = "Nome é obrigatório")
    @Size(max = 100)
    private String nome;

    @NotBlank @Email
    private String email;

    @Size(max = 20)
    private String telefone;

    private LocalDateTime dtCadastro;
    private Integer totalPropriedades;
}