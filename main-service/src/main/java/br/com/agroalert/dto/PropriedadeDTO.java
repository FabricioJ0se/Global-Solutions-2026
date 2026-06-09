package br.com.agroalert.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.hateoas.RepresentationModel;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PropriedadeDTO extends RepresentationModel<PropriedadeDTO> {

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "Nome da propriedade é obrigatório")
    @Size(max = 200)
    @Schema(example = "Fazenda Boa Vista")
    private String nome;

    @NotNull(message = "Latitude é obrigatória")
    @DecimalMin(value = "-90.0") @DecimalMax(value = "90.0")
    @Schema(example = "-23.5", description = "Latitude (graus decimais)")
    private BigDecimal lat;

    @NotNull(message = "Longitude é obrigatória")
    @DecimalMin(value = "-180.0") @DecimalMax(value = "180.0")
    @Schema(example = "-46.6", description = "Longitude (graus decimais)")
    private BigDecimal lon;

    @DecimalMin(value = "0.0")
    @Schema(example = "120.0", description = "Área em hectares")
    private BigDecimal areaHa;

    @Size(max = 100)
    @Schema(example = "soja")
    private String cultura;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Long agricultorId;
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private String agricultorNome;
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Integer totalAlertas;
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Integer alertasNaoLidos;
}