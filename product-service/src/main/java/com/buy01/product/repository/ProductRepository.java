package com.buy01.product.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.buy01.product.model.Product;

public interface ProductRepository extends MongoRepository<Product, String> {
    Slice<Product> findAllByOrderByCreatedAtDescIdDesc(Pageable pageable);

    Slice<Product> findBySellerIdOrderByCreatedAtDescIdDesc(String sellerId, Pageable pageable);

    boolean existsBySellerIdAndImageUrlsContaining(String sellerId, String imageUrl);

    void deleteBySellerId(String sellerId);
}
