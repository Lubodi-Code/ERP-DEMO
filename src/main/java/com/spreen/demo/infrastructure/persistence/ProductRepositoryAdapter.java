package com.spreen.demo.infrastructure.persistence;

import com.spreen.demo.application.ports.ProductRepository;
import com.spreen.demo.domain.product.CategoryReference;
import com.spreen.demo.domain.product.Product;
import com.spreen.demo.domain.product.ProductId;
import com.spreen.demo.domain.product.ProductImage;
import com.spreen.demo.domain.product.ProductName;
import com.spreen.demo.domain.product.SKU;
import com.spreen.demo.domain.product.Stock;
import com.spreen.demo.domain.shared.AuditInfo;
import com.spreen.demo.domain.shared.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Persistence adapter: maps between the Product aggregate and the JPA entity.
 */
@Component
@RequiredArgsConstructor
public class ProductRepositoryAdapter implements ProductRepository {

    private final ProductJpaRepository jpaRepository;

    @Override
    public Product save(Product product) {
        jpaRepository.save(toEntity(product));
        // The aggregate keeps its in-memory events; the entity is just a snapshot
        return product;
    }

    @Override
    public Optional<Product> findById(ProductId id) {
        return jpaRepository.findById(id.value()).map(this::toDomain);
    }

    @Override
    public Optional<Product> findBySku(SKU sku) {
        return jpaRepository.findBySku(sku.value()).map(this::toDomain);
    }

    @Override
    public List<Product> findAllActive() {
        return jpaRepository.findByActiveTrue().stream().map(this::toDomain).toList();
    }

    @Override
    public List<Product> findByStockLessThan(int threshold) {
        return jpaRepository.findByActiveTrueAndStockLessThan(threshold).stream().map(this::toDomain).toList();
    }

    @Override
    public boolean existsBySku(SKU sku) {
        return jpaRepository.existsBySku(sku.value());
    }

    private ProductEntity toEntity(Product product) {
        return ProductEntity.builder()
                .id(product.getId().value())
                .sku(product.getSku().value())
                .name(product.getName().value())
                .description(product.getDescription())
                .price(product.getPrice().amount())
                .currency(product.getPrice().currency().getCurrencyCode())
                .stock(product.getStock().value())
                .categoryId(product.getCategory().categoryId())
                .imageUrl(product.getImage() != null ? product.getImage().imageUrl() : null)
                .active(product.isActive())
                .createdBy(product.getAuditInfo().createdBy())
                .createdAt(product.getAuditInfo().createdAt())
                .updatedAt(product.getAuditInfo().updatedAt())
                .build();
    }

    private Product toDomain(ProductEntity entity) {
        return Product.rehydrate(
                ProductId.of(entity.getId()),
                SKU.of(entity.getSku()),
                ProductName.of(entity.getName()),
                entity.getDescription(),
                Money.of(entity.getPrice(), entity.getCurrency()),
                Stock.of(entity.getStock()),
                CategoryReference.of(entity.getCategoryId()),
                entity.getImageUrl() != null ? ProductImage.of(entity.getImageUrl()) : null,
                entity.isActive(),
                new AuditInfo(entity.getCreatedBy(), entity.getCreatedAt(), entity.getUpdatedAt()));
    }
}
