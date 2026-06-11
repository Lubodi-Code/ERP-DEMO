package com.spreen.demo.domain.product;

import com.spreen.demo.domain.common.AggregateRoot;
import com.spreen.demo.domain.product.events.ProductCreated;
import com.spreen.demo.domain.product.events.ProductDeactivated;
import com.spreen.demo.domain.product.events.ProductUpdated;
import com.spreen.demo.domain.product.events.StockChanged;
import com.spreen.demo.domain.shared.AuditInfo;
import com.spreen.demo.domain.shared.Money;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Product Aggregate Root.
 * All state changes go through behavior methods that register domain events.
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Product extends AggregateRoot {

    private ProductId id;
    private SKU sku;
    private ProductName name;
    private String description;
    private Money price;
    private Stock stock;
    private CategoryReference category;
    private ProductImage image;
    private boolean active;
    private AuditInfo auditInfo;

    private Product(
            ProductId id,
            SKU sku,
            ProductName name,
            String description,
            Money price,
            Stock stock,
            CategoryReference category,
            ProductImage image,
            boolean active,
            AuditInfo auditInfo
    ) {
        validatePrice(price);
        this.id = id;
        this.sku = sku;
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.category = category;
        this.image = image;
        this.active = active;
        this.auditInfo = auditInfo;
    }

    public static Product create(
            SKU sku,
            ProductName name,
            String description,
            Money price,
            Stock stock,
            CategoryReference category,
            ProductImage image,
            String createdBy
    ) {
        ProductId productId = ProductId.generate();
        Instant now = Instant.now();

        Product product = new Product(
                productId, sku, name, description, price, stock,
                category, image, true, AuditInfo.create(createdBy, now));

        product.registerEvent(new ProductCreated(productId, sku, name, price, now));
        return product;
    }

    /**
     * Rehydration factory for persistence adapters. Registers no events.
     */
    public static Product rehydrate(
            ProductId id,
            SKU sku,
            ProductName name,
            String description,
            Money price,
            Stock stock,
            CategoryReference category,
            ProductImage image,
            boolean active,
            AuditInfo auditInfo
    ) {
        return new Product(id, sku, name, description, price, stock, category, image, active, auditInfo);
    }

    public void update(ProductName name, String description, Money price, CategoryReference category) {
        validateActive();
        if (name != null) {
            this.name = name;
        }
        if (description != null) {
            this.description = description;
        }
        if (price != null) {
            validatePrice(price);
            this.price = price;
        }
        if (category != null) {
            this.category = category;
        }
        this.auditInfo = auditInfo.updateTimestamp();
        registerEvent(new ProductUpdated(this.id, Instant.now()));
    }

    public void incrementStock(int quantity, String reason) {
        validateActive();
        int oldStock = stock.value();
        this.stock = stock.increment(quantity);
        this.auditInfo = auditInfo.updateTimestamp();
        registerEvent(new StockChanged(this.id, oldStock, stock.value(), reason, Instant.now()));
    }

    public void decrementStock(int quantity, String reason) {
        validateActive();
        int oldStock = stock.value();
        this.stock = stock.decrement(quantity);
        this.auditInfo = auditInfo.updateTimestamp();
        registerEvent(new StockChanged(this.id, oldStock, stock.value(), reason, Instant.now()));
    }

    public void changeImage(ProductImage image) {
        validateActive();
        if (image == null) {
            throw new IllegalArgumentException("Image cannot be null");
        }
        this.image = image;
        this.auditInfo = auditInfo.updateTimestamp();
        registerEvent(new ProductUpdated(this.id, Instant.now()));
    }

    public void deactivate() {
        if (!active) {
            throw new IllegalStateException("Product is already inactive");
        }
        this.active = false;
        this.auditInfo = auditInfo.updateTimestamp();
        registerEvent(new ProductDeactivated(this.id, Instant.now()));
    }

    public boolean hasAvailableStock(int requiredQuantity) {
        return active && stock.hasAvailable(requiredQuantity);
    }

    private void validateActive() {
        if (!active) {
            throw new IllegalStateException("Cannot modify an inactive product");
        }
    }

    private static void validatePrice(Money price) {
        if (price == null) {
            throw new IllegalArgumentException("Price cannot be null");
        }
        if (price.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than 0");
        }
    }
}
