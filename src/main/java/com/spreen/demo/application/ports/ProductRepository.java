package com.spreen.demo.application.ports;

import com.spreen.demo.domain.product.Product;
import com.spreen.demo.domain.product.ProductId;
import com.spreen.demo.domain.product.SKU;

import java.util.List;
import java.util.Optional;

/**
 * Output port for product persistence (hexagonal architecture).
 */
public interface ProductRepository {

    Product save(Product product);

    Optional<Product> findById(ProductId id);

    Optional<Product> findBySku(SKU sku);

    List<Product> findAllActive();

    List<Product> findByStockLessThan(int threshold);

    boolean existsBySku(SKU sku);
}
