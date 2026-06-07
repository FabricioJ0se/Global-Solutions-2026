package br.com.alertaservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/alerta-service")
@Tag(name = "Alerta Service", description = "Endpoints do microserviço de alertas")
public class HealthController {

    @GetMapping("/health")
    @Operation(summary = "Verificar saúde do microserviço")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "servico", "agro-alert-alerta-service",
                "porta", 8081,
                "timestamp", LocalDateTime.now().toString(),
                "descricao", "Microserviço de processamento e notificação de alertas climáticos"
        ));
    }

    @GetMapping("/info")
    @Operation(summary = "Informações do microserviço")
    public ResponseEntity<Map<String, Object>> info() {
        return ResponseEntity.ok(Map.of(
                "nome", "AgroAlert - Alerta Service",
                "versao", "1.0.0",
                "responsabilidades", new String[]{
                        "Consumir eventos de alertas via RabbitMQ",
                        "Enviar notificações por e-mail para alertas ALTO e CRITICO",
                        "Registrar logs estruturados de alertas",
                        "Pronto para expansão: Push Notification, SMS, Webhook"
                },
                "tecnologias", new String[]{
                        "Spring Boot 3.2",
                        "Spring AMQP / RabbitMQ",
                        "Spring Mail",
                        "SpringDoc OpenAPI"
                }
        ));
    }
}
