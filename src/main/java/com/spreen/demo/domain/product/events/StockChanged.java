package com.spreen.demo.domain.product.events;

import com.spreen.demo.domain.common.DomainEvent;
import com.spreen.demo.domain.product.ProductId;

import java.time.Instant;

/**
 * Emitted when stock changes (increment or decrement).
 */
public record StockChanged(
        ProductId productId,
        int oldStock,
        int newStock,
        String reason,
        Instant timestamp
) implements DomainEvent {
}
