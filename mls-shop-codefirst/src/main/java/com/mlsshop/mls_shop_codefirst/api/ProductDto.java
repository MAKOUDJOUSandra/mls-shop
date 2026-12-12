package com.mlsshop.mls_shop_codefirst.api;


import java.math.BigDecimal;

/**
 * Model returned by the API: it is different from the Product entity of the database.
 * It contains only plain values (no link to other entities), so it can be turned into JSON safely.
 */
public record ProductDto(
        Integer id,
        String name,
        String brand,
        String sku,
        String material,
        BigDecimal price,
        Integer categoryId,
        String categoryName,
        boolean active) {
}