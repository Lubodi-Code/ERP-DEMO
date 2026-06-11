package com.spreen.demo.infrastructure.cache;

/**
 * Centralized cache names (simple in-memory by default, Redis in docker profile).
 */
public final class CacheNames {

    public static final String PRODUCTS_BY_ID = "products:byId";
    public static final String PRODUCTS_BY_SKU = "products:bySku";
    public static final String PRODUCTS_ACTIVE = "products:active";
    public static final String CATALOGS_BY_TYPE = "catalogs:byType";

    private CacheNames() {
    }
}
