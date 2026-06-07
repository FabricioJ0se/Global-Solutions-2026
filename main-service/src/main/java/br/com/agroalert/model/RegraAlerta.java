package br.com.agroalert.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "AGR_REGRA_ALERTA")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegraAlerta {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_agr_regra_alerta")
    @SequenceGenerator(name = "seq_agr_regra_alerta", sequenceName = "SEQ_AGR_REGRA_ALERTA", allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @Column(name = "nome", nullable = false, length = 150)
    private String nome;

    @Column(name = "condicao", nullable = false, length = 500)
    private String condicao;

    @Column(name = "nivel_risco", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private Alerta.NivelRisco nivelRisco;

    @Column(name = "mensagem_padrao", length = 500)
    private String mensagemPadrao;
}
