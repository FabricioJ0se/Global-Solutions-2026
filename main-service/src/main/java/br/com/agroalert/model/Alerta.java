package br.com.agroalert.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "AGR_ALERTA", indexes = {
        @Index(name = "idx_agr_alerta_propriedade", columnList = "propriedade_id"),
        @Index(name = "idx_agr_alerta_lido", columnList = "lido")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Alerta {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_agr_alerta")
    @SequenceGenerator(name = "seq_agr_alerta", sequenceName = "SEQ_AGR_ALERTA", allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "propriedade_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_agr_alerta_propriedade"))
    private Propriedade propriedade;

    @Column(name = "tipo_alerta", nullable = false, length = 80)
    private String tipoAlerta;

    @Column(name = "nivel_risco", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private NivelRisco nivelRisco;

    @Column(name = "descricao", length = 1000)
    private String descricao;

    @Column(name = "dt_geracao", nullable = false)
    private LocalDateTime dtGeracao;

    @Column(name = "lido", nullable = false)
    @Convert(converter = SimNaoConverter.class)
    @Builder.Default
    private Boolean lido = false;

    @PrePersist
    public void prePersist() {
        if (this.dtGeracao == null) {
            this.dtGeracao = LocalDateTime.now();
        }
    }

    public enum NivelRisco {
        BAIXO, MEDIO, ALTO, CRITICO
    }
}