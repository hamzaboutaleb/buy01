package com.buy01.product.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.buy01.product.model.Product;

public interface ProductRepository extends MongoRepository<Product, String> {
    List<Product> findAllByOrderByCreatedAtDesc();

    List<Product> findBySellerIdOrderByCreatedAtDesc(String sellerId);

    Optional<Product> findByIdAndSellerId(String id, String sellerId);
}
