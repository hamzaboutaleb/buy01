package com.buy01.product.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.buy01.product.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
class ImageUsageController {

    private final ProductRepository products;

    @GetMapping("/internal/images/usage")
    boolean usesImage(@RequestHeader("X-User-Id") String sellerId, @RequestParam String url) {
        return products.existsBySellerIdAndImageUrlsContaining(sellerId, url);
    }
}
