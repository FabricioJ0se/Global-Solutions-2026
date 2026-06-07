package br.com.alertaservice.service;

import br.com.alertaservice.dto.AlertaEventDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificacaoService {

    private final JavaMailSender mailSender;

    @Value("${notificacao.email.remetente}")
    private String remetente;

    @Value("${notificacao.email.habilitado:false}")
    private boolean emailHabilitado;

    /**
     * Ponto central de processamento de notificações.
     * Pode ser expandido para push notification, SMS, webhook etc.
     */
    public void processarNotificacao(AlertaEventDTO alerta) {
        log.info("Processando notificação para alerta: {} - {}", alerta.getTipoAlerta(), alerta.getNivelRisco());

        // Registrar log estruturado
        registrarLog(alerta);

        // Enviar e-mail se habilitado e for alerta crítico
        if (emailHabilitado && isCriticoOuAlto(alerta.getNivelRisco())) {
            enviarEmail(alerta);
        }

        // Aqui podem ser adicionados:
        // - Push notifications (Firebase FCM)
        // - SMS (Twilio)
        // - Webhook para sistemas externos
        // - Dashboard em tempo real (WebSocket)
    }

    private void registrarLog(AlertaEventDTO alerta) {
        String emoji = switch (alerta.getNivelRisco()) {
            case "CRITICO" -> "🔴";
            case "ALTO"    -> "🟠";
            case "MEDIO"   -> "🟡";
            default        -> "🟢";
        };
        log.warn("{} ALERTA {} | Propriedade: {} | {} | {}",
                emoji,
                alerta.getNivelRisco(),
                alerta.getPropriedadeNome(),
                alerta.getTipoAlerta(),
                alerta.getDescricao());
    }

    private void enviarEmail(AlertaEventDTO alerta) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(remetente);
            // Em produção: buscar e-mail do agricultor via main-service
            message.setTo("agricultor@exemplo.com");
            message.setSubject(String.format("[AgroAlert] %s - %s na propriedade %s",
                    alerta.getNivelRisco(), alerta.getTipoAlerta(), alerta.getPropriedadeNome()));
            message.setText(String.format("""
                    Olá,
                    
                    Um alerta foi gerado para sua propriedade.
                    
                    📍 Propriedade: %s
                    ⚠️  Tipo: %s
                    🔔 Nível de Risco: %s
                    📝 Descrição: %s
                    🕐 Data/Hora: %s
                    
                    Acesse o AgroAlert para mais detalhes e marcar como lido.
                    
                    Atenciosamente,
                    Equipe AgroAlert
                    """,
                    alerta.getPropriedadeNome(),
                    alerta.getTipoAlerta(),
                    alerta.getNivelRisco(),
                    alerta.getDescricao(),
                    alerta.getDtGeracao()));

            mailSender.send(message);
            log.info("E-mail de notificação enviado para alerta ID={}", alerta.getId());
        } catch (Exception e) {
            log.error("Falha ao enviar e-mail para alerta ID={}: {}", alerta.getId(), e.getMessage());
        }
    }

    private boolean isCriticoOuAlto(String nivelRisco) {
        return "CRITICO".equals(nivelRisco) || "ALTO".equals(nivelRisco);
    }
}
