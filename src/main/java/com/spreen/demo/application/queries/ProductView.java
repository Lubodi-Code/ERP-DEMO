package com.spreen.demo.application.queries;

import java.math.BigDecimal;

/**
 * Read model representation of a Product (CQRS read side).
 * Simplified view optimized for display and caching.
 */
public record ProductView(
        String id,
        String sku,
        String name,
        String description,
        BigDecimal price,
        String currency,
        Integer stock,
        String categoryId,
        String imageUrl,
        boolean active
) {
}
