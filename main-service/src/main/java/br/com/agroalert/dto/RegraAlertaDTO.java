package br.com.agroalert.dto;

import br.com.agroalert.model.Alerta.NivelRisco;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.hateoas.RepresentationModel;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RegraAlertaDTO extends RepresentationModel<RegraAlertaDTO> {

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank @Size(max = 150)
    @Schema(example = "Vento Extremo")
    private String nome;

    @NotBlank @Size(max = 500)
    @Schema(example = "velocidade_vento > 80",
            description = "Condição avaliada (ex.: temperatura > 40, umidade < 20, velocidade_vento > 80)")
    private String condicao;

    @NotNull
    @Schema(example = "CRITICO", description = "BAIXO, MEDIO, ALTO ou CRITICO")
    private NivelRisco nivelRisco;

    @Size(max = 500)
    @Schema(example = "Vendaval detectado! Proteja equipamentos e culturas.")
    private String mensagemPadrao;

    @Schema(example = "true")
    private Boolean ativa;
}