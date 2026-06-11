package com.spreen.demo.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductJpaRepository extends JpaRepository<ProductEntity, UUID> {

    Optional<ProductEntity> findBySku(String sku);

    List<ProductEntity> findByActiveTrue();

    List<ProductEntity> findByActiveTrueAndStockLessThan(int threshold);

    boolean existsBySku(String sku);
}
