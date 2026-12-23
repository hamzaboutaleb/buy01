package com.buy01.product.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.buy01.product.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
class SellerProductsController {

    private final ProductRepository products;

    @DeleteMapping("/internal/products")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteSellerProducts(@RequestHeader("X-User-Id") String sellerId) {
        products.deleteBySellerId(sellerId);
    }
}
