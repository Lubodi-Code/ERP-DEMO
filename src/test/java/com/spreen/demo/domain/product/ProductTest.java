package com.spreen.demo.domain.product;

import com.spreen.demo.domain.product.events.ProductCreated;
import com.spreen.demo.domain.product.events.StockChanged;
import com.spreen.demo.domain.shared.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductTest {

    private Product newProduct(int stock) {
        return Product.create(
                SKU.of("LAPTOP-001"),
                ProductName.of("Laptop Pro 15"),
                "Laptop profesional",
                Money.of(new BigDecimal("1499.99"), "USD"),
                Stock.of(stock),
                CategoryReference.of("cat-electronics"),
                null,
                "tester");
    }

    @Test
    void createRegistersProductCreatedEvent() {
        Product product = newProduct(10);

        assertEquals(1, product.getDomainEvents().size());
        assertInstanceOf(ProductCreated.class, product.getDomainEvents().get(0));
        assertTrue(product.isActive());
    }

    @Test
    void decrementStockRegistersStockChangedEvent() {
        Product product = newProduct(10);
        product.pullDomainEvents();

        product.decrementStock(4, "SALE");

        assertEquals(6, product.getStock().value());
        assertInstanceOf(StockChanged.class, product.getDomainEvents().get(0));
    }

    @Test
    void decrementBelowZeroFails() {
        Product product = newProduct(3);

        assertThrows(IllegalArgumentException.class, () -> product.decrementStock(5, "SALE"));
    }

    @Test
    void deactivatedProductRejectsModifications() {
        Product product = newProduct(10);
        product.deactivate();

        assertFalse(product.isActive());
        assertThrows(IllegalStateException.class, () -> product.incrementStock(1, "PURCHASE"));
    }

    @Test
    void invalidSkuIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> SKU.of("laptop-1"));
    }

    @Test
    void pullDomainEventsClearsTheList() {
        Product product = newProduct(10);

        assertEquals(1, product.pullDomainEvents().size());
        assertTrue(product.getDomainEvents().isEmpty());
    }
}
