package br.com.alertaservice.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AlertaEventDTO {

    private Long id;
    private Long propriedadeId;
    private String propriedadeNome;
    private String tipoAlerta;
    private String nivelRisco;
    private String descricao;
    private LocalDateTime dtGeracao;
    private Boolean lido;
}
