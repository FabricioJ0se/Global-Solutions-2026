package br.com.alertaservice.service;

import br.com.alertaservice.dto.AlertaEventDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertaConsumerService {

    private final NotificacaoService notificacaoService;

    /**
     * Consome eventos de alerta publicados pelo main-service via RabbitMQ.
     * Processa notificações, logs e futuras integrações (push, SMS, e-mail).
     */
    @RabbitListener(queues = "${rabbitmq.queue.alertas}")
    public void consumirAlerta(AlertaEventDTO alertaEvent) {
        log.info("📨 Alerta recebido via RabbitMQ | ID={} | Tipo={} | Nível={} | Propriedade={}",
                alertaEvent.getId(),
                alertaEvent.getTipoAlerta(),
                alertaEvent.getNivelRisco(),
                alertaEvent.getPropriedadeNome());

        try {
            notificacaoService.processarNotificacao(alertaEvent);
        } catch (Exception e) {
            log.error("Erro ao processar notificação do alerta ID={}: {}",
                    alertaEvent.getId(), e.getMessage(), e);
            // Em produção: enviar para dead letter queue (DLQ)
        }
    }
}
