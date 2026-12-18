package com.buy01.product.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.buy01.product.model.Product;

public record ProductResponse(
        String id,
        String sellerId,
        String name,
        String description,
        BigDecimal price,
        String currency,
        int quantity,
        List<String> imageUrls,
        Instant createdAt,
        Instant updatedAt) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.id(),
                product.sellerId(),
                product.name(),
                product.description(),
                product.price(),
                product.currency(),
                product.quantity(),
                product.imageUrls(),
                product.createdAt(),
                product.updatedAt());
    }
}
