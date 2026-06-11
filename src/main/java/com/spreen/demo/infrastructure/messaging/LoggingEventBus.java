package com.spreen.demo.infrastructure.messaging;

import com.spreen.demo.application.ports.EventBus;
import com.spreen.demo.domain.common.DomainEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Default event bus: logs domain events. Active when the docker profile is OFF.
 */
@Slf4j
@Component
@Profile("!docker")
public class LoggingEventBus implements EventBus {

    @Override
    public void publish(DomainEvent event) {
        log.info("[DOMAIN EVENT] {} -> {}", event.getClass().getSimpleName(), event);
    }
}
