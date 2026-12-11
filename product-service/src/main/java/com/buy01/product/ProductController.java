package com.buy01.product;

import com.buy01.product.model.Product;
import com.buy01.product.dto.ProductRequest;
import com.buy01.product.services.ProductQueryService;
import com.buy01.product.services.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductQueryService products;
    private final ProductService sellerProducts;

    @GetMapping
    public java.util.List<Product> listProducts() {
        return products.findAll();
    }

    @GetMapping("/{id}")
    public Product findProduct(@PathVariable String id) {
        return products.findById(id);
    }

    @PostMapping
    public ResponseEntity<Product> createProduct(
            @RequestHeader(name = "X-User-Id", required = false) String userId,
            @RequestHeader(name = "X-Role", required = false) String role,
            @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(sellerProducts.create(requireSeller(userId, role), request));
    }

    @PutMapping("/{id}")
    public Product updateProduct(
            @PathVariable String id,
            @RequestHeader(name = "X-User-Id", required = false) String userId,
            @RequestHeader(name = "X-Role", required = false) String role,
            @Valid @RequestBody ProductRequest request) {
        return sellerProducts.update(id, requireSeller(userId, role), request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable String id,
            @RequestHeader(name = "X-User-Id", required = false) String userId,
            @RequestHeader(name = "X-Role", required = false) String role) {
        sellerProducts.delete(id, requireSeller(userId, role));
        return ResponseEntity.noContent().build();
    }

    private String requireSeller(String userId, String role) {
        if (!StringUtils.hasText(userId)) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Authenticated seller identity is required.");
        }
        if (!"SELLER".equals(role)) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Seller account required.");
        }
        return userId;
    }
}
