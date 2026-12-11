package com.buy01.product;

import com.buy01.product.model.Product;
import com.buy01.product.services.ProductQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductQueryService products;

    @GetMapping
    public java.util.List<Product> listProducts() {
        return products.findAll();
    }

    @GetMapping("/{id}")
    public Product findProduct(@PathVariable String id) {
        return products.findById(id);
    }
}
