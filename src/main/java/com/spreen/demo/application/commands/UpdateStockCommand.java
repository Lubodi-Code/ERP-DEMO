package com.spreen.demo.application.commands;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Command to update product stock.
 * Positive quantity = increment, negative = decrement.
 */
public record UpdateStockCommand(

        @NotBlank(message = "Product ID cannot be null or blank")
        String productId,

        @NotNull(message = "Quantity cannot be null")
        Integer quantity,

        @NotBlank(message = "Reason cannot be null or blank")
        @Size(min = 3, max = 100, message = "Reason must be between 3 and 100 characters")
        String reason
) {

    public UpdateStockCommand {
        if (quantity != null && quantity == 0) {
            throw new IllegalArgumentException("Quantity cannot be zero");
        }
    }

    public boolean isIncrement() {
        return quantity != null && quantity > 0;
    }

    public int absoluteQuantity() {
        return quantity != null ? Math.abs(quantity) : 0;
    }
}
