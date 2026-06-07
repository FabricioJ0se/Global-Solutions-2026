package br.com.agroalert.service;

import br.com.agroalert.dto.AlertaDTO;
import br.com.agroalert.exception.ResourceNotFoundException;
import br.com.agroalert.model.Alerta;
import br.com.agroalert.model.Propriedade;
import br.com.agroalert.repository.AlertaRepository;
import br.com.agroalert.repository.PropriedadeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertaService {

    private final AlertaRepository alertaRepository;
    private final PropriedadeRepository propriedadeRepository;
    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange.alertas}")
    private String exchangeAlertas;

    @Value("${rabbitmq.routing-key.alertas}")
    private String routingKeyAlertas;

    @Cacheable(value = "alertas", key = "#propriedadeId + '-' + #pageable.pageNumber")
    public Page<AlertaDTO> listarPorPropriedade(Long propriedadeId, Pageable pageable) {
        return alertaRepository.findByPropriedadeId(propriedadeId, pageable)
                .map(this::toDTO);
    }

    @Cacheable(value = "alertas-agricultor", key = "#agricultorId + '-' + #pageable.pageNumber")
    public Page<AlertaDTO> listarPorAgricultor(Long agricultorId, Pageable pageable) {
        return alertaRepository.findByAgricultorId(agricultorId, pageable)
                .map(this::toDTO);
    }

    public AlertaDTO buscarPorId(Long id) {
        return toDTO(alertaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alerta", id)));
    }

    @Transactional
    @CacheEvict(value = {"alertas", "alertas-agricultor"}, allEntries = true)
    public AlertaDTO criar(Long propriedadeId, AlertaDTO dto) {
        Propriedade propriedade = propriedadeRepository.findById(propriedadeId)
                .orElseThrow(() -> new ResourceNotFoundException("Propriedade", propriedadeId));

        Alerta alerta = Alerta.builder()
                .propriedade(propriedade)
                .tipoAlerta(dto.getTipoAlerta())
                .nivelRisco(dto.getNivelRisco())
                .descricao(dto.getDescricao())
                .dtGeracao(LocalDateTime.now())
                .lido(false)
                .build();

        Alerta salvo = alertaRepository.save(alerta);

        // Publicar evento no RabbitMQ
        publicarEventoAlerta(salvo);

        return toDTO(salvo);
    }

    @Transactional
    @CacheEvict(value = {"alertas", "alertas-agricultor"}, allEntries = true)
    public AlertaDTO marcarComoLido(Long id) {
        Alerta alerta = alertaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alerta", id));
        alerta.setLido(true);
        return toDTO(alertaRepository.save(alerta));
    }

    @Transactional
    @CacheEvict(value = {"alertas", "alertas-agricultor"}, allEntries = true)
    public int marcarTodosComoLido(Long propriedadeId) {
        return alertaRepository.marcarTodosComoLido(propriedadeId);
    }

    private void publicarEventoAlerta(Alerta alerta) {
        try {
            AlertaDTO dto = toDTO(alerta);
            rabbitTemplate.convertAndSend(exchangeAlertas, routingKeyAlertas, dto);
            log.info("Evento de alerta publicado no RabbitMQ. AlertaId={}, Tipo={}, NivelRisco={}",
                    alerta.getId(), alerta.getTipoAlerta(), alerta.getNivelRisco());
        } catch (Exception e) {
            log.error("Erro ao publicar alerta no RabbitMQ: {}", e.getMessage(), e);
            // Não lançar exceção para não reverter a transação
        }
    }

    public AlertaDTO toDTO(Alerta a) {
        return AlertaDTO.builder()
                .id(a.getId())
                .propriedadeId(a.getPropriedade().getId())
                .propriedadeNome(a.getPropriedade().getNome())
                .tipoAlerta(a.getTipoAlerta())
                .nivelRisco(a.getNivelRisco())
                .descricao(a.getDescricao())
                .dtGeracao(a.getDtGeracao())
                .lido(a.getLido())
                .build();
    }
}
