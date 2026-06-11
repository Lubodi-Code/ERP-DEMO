package com.spreen.demo.domain.product;

/**
 * Product name. Between 3 and 200 characters.
 */
public record ProductName(String value) {

    public ProductName {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("ProductName cannot be null or blank");
        }
        if (value.length() < 3 || value.length() > 200) {
            throw new IllegalArgumentException("ProductName must be between 3 and 200 characters");
        }
    }

    public static ProductName of(String value) {
        return new ProductName(value);
    }
}
