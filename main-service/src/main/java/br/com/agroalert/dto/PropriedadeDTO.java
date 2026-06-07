package br.com.agroalert.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.hateoas.RepresentationModel;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PropriedadeDTO extends RepresentationModel<PropriedadeDTO> {

    private Long id;

    @NotBlank(message = "Nome da propriedade é obrigatório")
    @Size(max = 200)
    private String nome;

    @NotNull(message = "Latitude é obrigatória")
    @DecimalMin(value = "-90.0") @DecimalMax(value = "90.0")
    private BigDecimal lat;

    @NotNull(message = "Longitude é obrigatória")
    @DecimalMin(value = "-180.0") @DecimalMax(value = "180.0")
    private BigDecimal lon;

    @DecimalMin(value = "0.0")
    private BigDecimal areaHa;

    @Size(max = 100)
    private String cultura;

    private Long agricultorId;
    private String agricultorNome;
    private Integer totalAlertas;
    private Integer alertasNaoLidos;
}
