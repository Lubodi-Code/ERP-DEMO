package com.spreen.demo.infrastructure.readmodel;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

/**
 * Catalog read model stored in MongoDB (CQRS read side).
 * Requires the docker profile (MongoDB running via docker-compose).
 */
@Document(collection = "catalogs")
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CatalogDocument {

    public record CatalogItem(String code, String value, String description, Integer displayOrder) {
    }

    @Id
    private String id;
    private String type;
    private String name;
    private String description;
    private boolean active;
    private Instant createdAt;
    private Instant updatedAt;
    private List<CatalogItem> items;
}
