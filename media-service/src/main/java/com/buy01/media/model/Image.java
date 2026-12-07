package com.buy01.media.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("images")
public record Image(@Id String id, String sellerId, String contentType) {
}
