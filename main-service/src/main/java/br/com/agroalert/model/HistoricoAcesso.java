package br.com.agroalert.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "AGR_HISTORICO_ACESSO", indexes = {
        @Index(name = "idx_agr_historico_agricultor", columnList = "agricultor_id"),
        @Index(name = "idx_agr_historico_dt", columnList = "dt_acesso")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HistoricoAcesso {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_agr_historico_acesso")
    @SequenceGenerator(name = "seq_agr_historico_acesso", sequenceName = "AGR_SEQ_HISTORICO", allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agricultor_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_agr_historico_agricultor"))
    private Agricultor agricultor;

    @Column(name = "dt_acesso", nullable = false)
    private LocalDateTime dtAcesso;

    @Column(name = "acao", length = 200)
    private String acao;

    @Column(name = "ip_origem", length = 50)
    private String ipOrigem;

    @PrePersist
    public void prePersist() {
        if (this.dtAcesso == null) {
            this.dtAcesso = LocalDateTime.now();
        }
    }
}
