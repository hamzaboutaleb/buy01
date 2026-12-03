package com.buy01.product;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
public class ProductController {

    @GetMapping("/products")
    public List<?> listProducts() {
        log.debug("Listing products");
        return List.of();
    }
}
