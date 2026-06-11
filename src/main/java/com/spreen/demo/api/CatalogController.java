package com.spreen.demo.api;

import com.spreen.demo.infrastructure.readmodel.CatalogDocument;
import com.spreen.demo.infrastructure.readmodel.CatalogMongoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Catalog read side (CQRS) backed by MongoDB.
 * Needs MongoDB up (docker compose) — otherwise requests will fail with 503-ish errors.
 */
@RestController
@RequestMapping("/api/catalogs")
@RequiredArgsConstructor
public class CatalogController {

    private final CatalogMongoRepository catalogRepository;

    @GetMapping
    public List<CatalogDocument> findAll() {
        return catalogRepository.findAll();
    }

    @GetMapping("/{type}")
    public CatalogDocument findByType(@PathVariable String type) {
        return catalogRepository.findByType(type.toUpperCase())
                .orElseThrow(() -> new NoSuchElementException("Catalog not found with type: " + type));
    }
}
