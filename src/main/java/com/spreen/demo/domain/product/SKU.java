package com.spreen.demo.domain.product;

import java.util.regex.Pattern;

/**
 * Stock Keeping Unit. Unique and immutable after creation.
 * Pattern: LAPTOP-001
 */
public record SKU(String value) {

    private static final Pattern PATTERN = Pattern.compile("^[A-Z]+-\\d{3}$");

    public SKU {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("SKU cannot be null or blank");
        }
        if (!PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException("SKU must match pattern LETTERS-999 (e.g. LAPTOP-001)");
        }
    }

    public static SKU of(String value) {
        return new SKU(value);
    }
}
