package com.shopwave.catalog;

import java.math.BigDecimal;

/**
 * A ShopWave catalog product.
 *
 * Java record: immutable, and Jackson serialises it to JSON without
 * getters or an ObjectMapper configuration.
 */
public record Product(
        String sku,
        String name,
        String category,
        BigDecimal price,
        int stock,
        String description
) {
    public boolean inStock() {
        return stock > 0;
    }
}
