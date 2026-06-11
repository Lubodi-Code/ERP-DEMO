package com.spreen.demo.domain.product.events;

import com.spreen.demo.domain.common.DomainEvent;
import com.spreen.demo.domain.product.ProductId;

import java.time.Instant;

/**
 * Emitted when product info is updated.
 */
public record ProductUpdated(ProductId productId, Instant timestamp) implements DomainEvent {
}
