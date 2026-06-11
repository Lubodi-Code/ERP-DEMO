package com.spreen.demo.domain.product.events;

import com.spreen.demo.domain.common.DomainEvent;
import com.spreen.demo.domain.product.ProductId;
import com.spreen.demo.domain.product.ProductName;
import com.spreen.demo.domain.product.SKU;
import com.spreen.demo.domain.shared.Money;

import java.time.Instant;

/**
 * Emitted when a new product is created. Triggers sync to the read model (CQRS).
 */
public record ProductCreated(
        ProductId productId,
        SKU sku,
        ProductName name,
        Money price,
        Instant timestamp
) implements DomainEvent {
}
