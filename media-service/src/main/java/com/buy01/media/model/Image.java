package com.buy01.media.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("images")
@CompoundIndex(name = "seller_image_order", def = "{'sellerId': 1, 'createdAt': -1, '_id': -1}")
public record Image(@Id String id, String sellerId, String contentType, Instant createdAt) {

    public String url() {
        return "/media/images/" + id;
    }
}
