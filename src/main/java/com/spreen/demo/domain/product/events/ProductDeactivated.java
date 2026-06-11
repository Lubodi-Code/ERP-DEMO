package com.spreen.demo.domain.product.events;

import com.spreen.demo.domain.common.DomainEvent;
import com.spreen.demo.domain.product.ProductId;

import java.time.Instant;

/**
 * Emitted when a product is deactivated.
 */
public record ProductDeactivated(ProductId productId, Instant timestamp) implements DomainEvent {
}
