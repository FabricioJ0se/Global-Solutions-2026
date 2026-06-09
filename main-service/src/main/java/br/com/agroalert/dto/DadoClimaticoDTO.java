package br.com.agroalert.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.hateoas.RepresentationModel;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DadoClimaticoDTO extends RepresentationModel<DadoClimaticoDTO> {

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Long propriedadeId;
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private String propriedadeNome;

    @NotNull
    @DecimalMin("-60.0") @DecimalMax("60.0")
    @Schema(example = "42.0", description = "Temperatura em °C")
    private BigDecimal temperatura;

    @NotNull
    @DecimalMin("0.0") @DecimalMax("100.0")
    @Schema(example = "15.0", description = "Umidade relativa do ar (%)")
    private BigDecimal umidade;

    @NotNull
    @DecimalMin("0.0")
    @Schema(example = "60.0", description = "Precipitação acumulada (mm)")
    private BigDecimal precipitacao;

    @NotNull
    @DecimalMin("0.0")
    @Schema(example = "70.0", description = "Velocidade do vento (km/h)")
    private BigDecimal velocidadeVento;

    @Schema(example = "2026-06-07T15:40:00",
            description = "Data/hora da coleta (opcional; se omitido, usa o momento atual)")
    private LocalDateTime dtColeta;
}