package com.spreen.demo.infrastructure.readmodel;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface CatalogMongoRepository extends MongoRepository<CatalogDocument, String> {

    Optional<CatalogDocument> findByType(String type);
}
