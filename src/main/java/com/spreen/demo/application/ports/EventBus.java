package com.spreen.demo.application.ports;

import com.spreen.demo.domain.common.DomainEvent;

import java.util.List;

/**
 * Output port for publishing domain events (RabbitMQ in docker profile, logging by default).
 */
public interface EventBus {

    void publish(DomainEvent event);

    default void publishAll(List<DomainEvent> events) {
        events.forEach(this::publish);
    }
}
