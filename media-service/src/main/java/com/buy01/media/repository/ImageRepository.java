package com.buy01.media.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.buy01.media.model.Image;

public interface ImageRepository extends MongoRepository<Image, String> {
    Optional<Image> findByIdAndSellerId(String id, String sellerId);

    long countBySellerIdAndIdIn(String sellerId, List<String> ids);
}
