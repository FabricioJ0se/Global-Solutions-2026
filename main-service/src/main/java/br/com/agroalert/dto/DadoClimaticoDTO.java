package br.com.agroalert.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.hateoas.RepresentationModel;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DadoClimaticoDTO extends RepresentationModel<DadoClimaticoDTO> {

    private Long id;
    private Long propriedadeId;
    private String propriedadeNome;

    @DecimalMin("-60.0") @DecimalMax("60.0")
    private BigDecimal temperatura;

    @DecimalMin("0.0") @DecimalMax("100.0")
    private BigDecimal umidade;

    @DecimalMin("0.0")
    private BigDecimal precipitacao;

    @DecimalMin("0.0")
    private BigDecimal velocidadeVento;

    private LocalDateTime dtColeta;
}
