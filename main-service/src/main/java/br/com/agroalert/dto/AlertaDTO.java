package br.com.agroalert.dto;

import br.com.agroalert.model.Alerta.NivelRisco;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.hateoas.RepresentationModel;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AlertaDTO extends RepresentationModel<AlertaDTO> {

    private Long id;
    private Long propriedadeId;
    private String propriedadeNome;

    @NotBlank
    @Size(max = 80)
    private String tipoAlerta;

    @NotNull
    private NivelRisco nivelRisco;

    @Size(max = 1000)
    private String descricao;

    private LocalDateTime dtGeracao;
    private Boolean lido;
}
