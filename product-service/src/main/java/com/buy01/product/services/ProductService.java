package com.buy01.product.services;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.buy01.product.dto.ProductRequest;
import com.buy01.product.dto.ProductResponse;
import com.buy01.product.model.Product;
import com.buy01.product.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {

    private static final String CURRENCY = "MAD";

    private final ProductRepository products;

    public List<ProductResponse> findAll() {
        return products.findAllByOrderByCreatedAtDesc().stream().map(ProductResponse::from).toList();
    }

    public ProductResponse findById(String id) {
        return products.findById(id).map(ProductResponse::from).orElseThrow(this::notFound);
    }

    public ProductResponse create(String sellerId, ProductRequest request) {
        Instant now = Instant.now();
        var product = new Product(null, sellerId, request.name().strip(), request.description().strip(),
                request.price(), CURRENCY, imageUrls(request), now, now);
        return ProductResponse.from(products.insert(product));
    }

    public ProductResponse update(String id, String sellerId, ProductRequest request) {
        var current = findOwnedProduct(id, sellerId);
        var updated = new Product(current.id(), sellerId, request.name().strip(), request.description().strip(),
                request.price(), current.currency(), imageUrls(request), current.createdAt(), Instant.now());
        return ProductResponse.from(products.save(updated));
    }

    public void delete(String id, String sellerId) {
        products.delete(findOwnedProduct(id, sellerId));
    }

    private List<String> imageUrls(ProductRequest request) {
        return request.imageUrls() == null ? List.of() : List.copyOf(request.imageUrls());
    }

    private Product findOwnedProduct(String id, String sellerId) {
        return products.findByIdAndSellerId(id, sellerId)
                .orElseThrow(this::notFound);
    }

    private ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found.");
    }
}
