package br.com.agroalert.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "AGR_DADO_CLIMATICO", indexes = {
        @Index(name = "idx_agr_dado_clima_propriedade", columnList = "propriedade_id"),
        @Index(name = "idx_agr_dado_clima_dt", columnList = "dt_coleta")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DadoClimatico {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_agr_dado_climatico")
    @SequenceGenerator(name = "seq_agr_dado_climatico", sequenceName = "AGR_SEQ_DADO_CLIMATICO", allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "propriedade_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_agr_dado_clima_propriedade"))
    private Propriedade propriedade;

    @Column(name = "temperatura", precision = 5, scale = 2)
    private BigDecimal temperatura;

    @Column(name = "umidade", precision = 5, scale = 2)
    private BigDecimal umidade;

    @Column(name = "precipitacao", precision = 7, scale = 2)
    private BigDecimal precipitacao;

    @Column(name = "velocidade_vento", precision = 6, scale = 2)
    private BigDecimal velocidadeVento;

    @Column(name = "dt_coleta", nullable = false)
    private LocalDateTime dtColeta;

    @PrePersist
    public void prePersist() {
        if (this.dtColeta == null) {
            this.dtColeta = LocalDateTime.now();
        }
    }
}
