package com.buy01.product.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("products")
public record Product(
        @Id String id,
        @Indexed String sellerId,
        String name,
        String description,
        BigDecimal price,
        String currency,
        List<String> imageUrls,
        Instant createdAt,
        Instant updatedAt) {
}
