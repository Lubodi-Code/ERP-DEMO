package com.spreen.demo.application.services;

import com.spreen.demo.application.commands.CreateProductCommand;
import com.spreen.demo.application.commands.UpdateStockCommand;
import com.spreen.demo.application.ports.EventBus;
import com.spreen.demo.application.ports.ImageStorage;
import com.spreen.demo.application.ports.ProductRepository;
import com.spreen.demo.application.queries.ProductView;
import com.spreen.demo.domain.product.CategoryReference;
import com.spreen.demo.domain.product.Product;
import com.spreen.demo.domain.product.ProductId;
import com.spreen.demo.domain.product.ProductImage;
import com.spreen.demo.domain.product.ProductName;
import com.spreen.demo.domain.product.SKU;
import com.spreen.demo.domain.product.Stock;
import com.spreen.demo.domain.shared.Money;
import com.spreen.demo.infrastructure.cache.CacheNames;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Application service (use cases) for the Product aggregate.
 * Coordinates domain, persistence, cache, events and storage ports.
 */
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final EventBus eventBus;
    private final ImageStorage imageStorage;

    @Transactional
    @CacheEvict(cacheNames = {CacheNames.PRODUCTS_BY_ID, CacheNames.PRODUCTS_BY_SKU, CacheNames.PRODUCTS_ACTIVE}, allEntries = true)
    public ProductView create(CreateProductCommand command) {
        SKU sku = SKU.of(command.sku());
        if (productRepository.existsBySku(sku)) {
            throw new IllegalArgumentException("A product with SKU " + command.sku() + " already exists");
        }

        Product product = Product.create(
                sku,
                ProductName.of(command.name()),
                command.description(),
                Money.of(command.price(), command.currency()),
                Stock.of(command.stock()),
                CategoryReference.of(command.categoryId()),
                command.imageUrl() != null && !command.imageUrl().isBlank()
                        ? ProductImage.of(command.imageUrl()) : null,
                command.createdBy());

        Product saved = productRepository.save(product);
        eventBus.publishAll(saved.pullDomainEvents());
        return toView(saved);
    }

    @Cacheable(cacheNames = CacheNames.PRODUCTS_BY_ID, key = "#productId")
    @Transactional(readOnly = true)
    public ProductView findById(String productId) {
        return toView(getProduct(productId));
    }

    @Cacheable(cacheNames = CacheNames.PRODUCTS_BY_SKU, key = "#sku")
    @Transactional(readOnly = true)
    public ProductView findBySku(String sku) {
        return productRepository.findBySku(SKU.of(sku))
                .map(this::toView)
                .orElseThrow(() -> new NoSuchElementException("Product not found with SKU: " + sku));
    }

    @Cacheable(cacheNames = CacheNames.PRODUCTS_ACTIVE)
    @Transactional(readOnly = true)
    public List<ProductView> findAllActive() {
        return productRepository.findAllActive().stream().map(this::toView).toList();
    }

    @Transactional
    @CacheEvict(cacheNames = {CacheNames.PRODUCTS_BY_ID, CacheNames.PRODUCTS_BY_SKU, CacheNames.PRODUCTS_ACTIVE}, allEntries = true)
    public ProductView updateStock(UpdateStockCommand command) {
        Product product = getProduct(command.productId());

        if (command.isIncrement()) {
            product.incrementStock(command.absoluteQuantity(), command.reason());
        } else {
            product.decrementStock(command.absoluteQuantity(), command.reason());
        }

        Product saved = productRepository.save(product);
        eventBus.publishAll(saved.pullDomainEvents());
        return toView(saved);
    }

    @Transactional
    @CacheEvict(cacheNames = {CacheNames.PRODUCTS_BY_ID, CacheNames.PRODUCTS_BY_SKU, CacheNames.PRODUCTS_ACTIVE}, allEntries = true)
    public void deactivate(String productId) {
        Product product = getProduct(productId);
        product.deactivate();
        Product saved = productRepository.save(product);
        eventBus.publishAll(saved.pullDomainEvents());
    }

    @Transactional
    @CacheEvict(cacheNames = {CacheNames.PRODUCTS_BY_ID, CacheNames.PRODUCTS_BY_SKU, CacheNames.PRODUCTS_ACTIVE}, allEntries = true)
    public ProductView uploadImage(String productId, String fileName, byte[] content) {
        Product product = getProduct(productId);
        String imageUrl = imageStorage.store(fileName, content);
        product.changeImage(ProductImage.of(imageUrl));
        Product saved = productRepository.save(product);
        eventBus.publishAll(saved.pullDomainEvents());
        return toView(saved);
    }

    private Product getProduct(String productId) {
        return productRepository.findById(ProductId.of(productId))
                .orElseThrow(() -> new NoSuchElementException("Product not found with id: " + productId));
    }

    private ProductView toView(Product product) {
        return new ProductView(
                product.getId().value().toString(),
                product.getSku().value(),
                product.getName().value(),
                product.getDescription(),
                product.getPrice().amount(),
                product.getPrice().currency().getCurrencyCode(),
                product.getStock().value(),
                product.getCategory().categoryId(),
                product.getImage() != null ? product.getImage().imageUrl() : null,
                product.isActive());
    }
}
