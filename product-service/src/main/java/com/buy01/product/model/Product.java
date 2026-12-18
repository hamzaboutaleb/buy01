package com.buy01.product.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("products")
@CompoundIndex(name = "catalog_order", def = "{'createdAt': -1, '_id': -1}")
@CompoundIndex(name = "seller_catalog_order", def = "{'sellerId': 1, 'createdAt': -1, '_id': -1}")
public record Product(
        @Id String id,
        String sellerId,
        String name,
        String description,
        BigDecimal price,
        String currency,
        Integer quantity,
        List<String> imageUrls,
        Instant createdAt,
        Instant updatedAt) {

    public Product {
        // Products saved before stock tracking have no quantity.
        quantity = quantity == null ? 0 : quantity;
    }
}
