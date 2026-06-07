package br.com.agroalert.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${rabbitmq.exchange.alertas}")
    private String exchangeAlertas;

    @Value("${rabbitmq.queue.alertas}")
    private String queueAlertas;

    @Value("${rabbitmq.routing-key.alertas}")
    private String routingKeyAlertas;

    @Bean
    public DirectExchange alertasExchange() {
        return new DirectExchange(exchangeAlertas, true, false);
    }

    @Bean
    public Queue alertasQueue() {
        return QueueBuilder.durable(queueAlertas)
                .withArgument("x-dead-letter-exchange", exchangeAlertas + ".dlx")
                .build();
    }

    @Bean
    public Binding alertasBinding(Queue alertasQueue, DirectExchange alertasExchange) {
        return BindingBuilder
                .bind(alertasQueue)
                .to(alertasExchange)
                .with(routingKeyAlertas);
    }

    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter());
        factory.setConcurrentConsumers(3);
        factory.setMaxConcurrentConsumers(10);
        return factory;
    }
}
