package com.spreen.demo.application.commands;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Command to create a new product. Value objects flattened to primitives.
 */
public record CreateProductCommand(

        @NotBlank(message = "SKU cannot be null or blank")
        String sku,

        @NotBlank(message = "Product name cannot be null or blank")
        @Size(min = 3, max = 200, message = "Product name must be between 3 and 200 characters")
        String name,

        @Size(max = 1000, message = "Description cannot exceed 1000 characters")
        String description,

        @NotNull(message = "Price cannot be null")
        @DecimalMin(value = "0.01", message = "Price must be greater than 0")
        BigDecimal price,

        @NotBlank(message = "Currency cannot be null or blank")
        @Pattern(regexp = "^[A-Z]{3}$", message = "Currency must be a 3-letter ISO code (e.g., USD, MXN)")
        String currency,

        @NotNull(message = "Stock cannot be null")
        @Min(value = 0, message = "Stock cannot be negative")
        Integer stock,

        @NotBlank(message = "Category ID cannot be null or blank")
        String categoryId,

        String imageUrl,

        @NotBlank(message = "Created by cannot be null or blank")
        String createdBy
) {
}
