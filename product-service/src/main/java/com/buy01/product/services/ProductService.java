package com.buy01.product.services;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.buy01.product.dto.ProductRequest;
import com.buy01.product.model.Product;
import com.buy01.product.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {

    private static final String CURRENCY = "MAD";

    private final ProductRepository products;

    public Product create(String sellerId, ProductRequest request) {
        Instant now = Instant.now();
        return products.insert(new Product(
                null,
                sellerId,
                request.name().trim(),
                request.description().trim(),
                request.price(),
                CURRENCY,
                imageUrls(request),
                now,
                now));
    }

    public Product update(String id, String sellerId, ProductRequest request) {
        Product current = findOwnedProduct(id, sellerId);
        Product updated = new Product(
                current.id(),
                current.sellerId(),
                request.name().trim(),
                request.description().trim(),
                request.price(),
                current.currency(),
                imageUrls(request),
                current.createdAt(),
                Instant.now());
        return products.save(updated);
    }

    public void delete(String id, String sellerId) {
        products.delete(findOwnedProduct(id, sellerId));
    }

    private List<String> imageUrls(ProductRequest request) {
        return request.imageUrls() == null ? List.of() : List.copyOf(request.imageUrls());
    }

    private Product findOwnedProduct(String id, String sellerId) {
        return products.findByIdAndSellerId(id, sellerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found."));
    }
}
