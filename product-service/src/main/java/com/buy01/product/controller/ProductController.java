package com.buy01.product.controller;

import static com.buy01.product.security.SellerIdentity.requireSeller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.buy01.product.dto.ProductRequest;
import com.buy01.product.dto.ProductResponse;
import com.buy01.product.services.ProductService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService products;

    @GetMapping
    public ResponseEntity<List<ProductResponse>> listProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var result = products.findPage(page, size);
        return ResponseEntity.ok()
                .header("X-Has-Next", Boolean.toString(result.hasNext()))
                .body(result.getContent());
    }

    @GetMapping("/{id}")
    public ProductResponse findProduct(@PathVariable String id) {
        return products.findById(id);
    }

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
            @RequestHeader(name = "X-User-Id", required = false) String userId,
            @RequestHeader(name = "X-Role", required = false) String role,
            @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(products.create(requireSeller(userId, role), request));
    }

    @PutMapping("/{id}")
    public ProductResponse updateProduct(
            @PathVariable String id,
            @RequestHeader(name = "X-User-Id", required = false) String userId,
            @RequestHeader(name = "X-Role", required = false) String role,
            @Valid @RequestBody ProductRequest request) {
        return products.update(id, requireSeller(userId, role), request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable String id,
            @RequestHeader(name = "X-User-Id", required = false) String userId,
            @RequestHeader(name = "X-Role", required = false) String role) {
        products.delete(id, requireSeller(userId, role));
        return ResponseEntity.noContent().build();
    }
}
