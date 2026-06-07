package br.com.agroalert.dto;

import br.com.agroalert.model.Alerta.NivelRisco;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.hateoas.RepresentationModel;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RegraAlertaDTO extends RepresentationModel<RegraAlertaDTO> {

    private Long id;

    @NotBlank @Size(max = 150)
    private String nome;

    @NotBlank @Size(max = 500)
    private String condicao;

    @NotNull
    private NivelRisco nivelRisco;

    @Size(max = 500)
    private String mensagemPadrao;

    private Boolean ativa;
}
