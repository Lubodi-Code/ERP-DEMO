package com.spreen.demo.infrastructure.messaging;

import com.spreen.demo.application.ports.EventBus;
import com.spreen.demo.domain.common.DomainEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * Publishes domain events to RabbitMQ (docker profile only).
 * Routing key: product.{event-name-lowercase}
 */
@Slf4j
@Component
@Profile("docker")
@RequiredArgsConstructor
public class RabbitEventBus implements EventBus {

    private final RabbitTemplate rabbitTemplate;

    @Override
    public void publish(DomainEvent event) {
        String routingKey = "product." + event.getClass().getSimpleName().toLowerCase(Locale.ROOT);
        rabbitTemplate.convertAndSend(RabbitConfig.EVENTS_EXCHANGE, routingKey, event);
        log.info("[RABBITMQ] published {} with routing key {}", event.getClass().getSimpleName(), routingKey);
    }
}
