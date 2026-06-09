package br.com.agroalert.dto;

import br.com.agroalert.model.Alerta.NivelRisco;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.hateoas.RepresentationModel;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AlertaDTO extends RepresentationModel<AlertaDTO> {

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Long propriedadeId;
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private String propriedadeNome;

    @NotBlank
    @Size(max = 80)
    @Schema(example = "Seca Critica")
    private String tipoAlerta;

    @NotNull
    @Schema(example = "ALTO", description = "BAIXO, MEDIO, ALTO ou CRITICO")
    private NivelRisco nivelRisco;

    @Size(max = 1000)
    @Schema(example = "Umidade do solo abaixo do nivel critico para a cultura.")
    private String descricao;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime dtGeracao;
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Boolean lido;
}