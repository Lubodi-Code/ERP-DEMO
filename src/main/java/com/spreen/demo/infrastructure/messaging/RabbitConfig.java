package com.spreen.demo.infrastructure.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * RabbitMQ topology for domain events (docker profile only).
 */
@Configuration
@Profile("docker")
public class RabbitConfig {

    public static final String EVENTS_EXCHANGE = "erp.events";
    public static final String PRODUCT_EVENTS_QUEUE = "erp.events.product";

    @Bean
    TopicExchange eventsExchange() {
        return new TopicExchange(EVENTS_EXCHANGE, true, false);
    }

    @Bean
    Queue productEventsQueue() {
        return new Queue(PRODUCT_EVENTS_QUEUE, true);
    }

    @Bean
    Binding productEventsBinding() {
        return BindingBuilder.bind(productEventsQueue())
                .to(eventsExchange())
                .with("product.#");
    }

    @Bean
    MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
