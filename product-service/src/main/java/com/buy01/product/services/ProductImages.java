package com.buy01.product.services;

import java.util.List;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
class ProductImages {

    private static final Pattern IMAGE_PATH = Pattern.compile(
            "/media/images/([a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12})");

    private final RestClient mediaClient;

    List<String> validate(String sellerId, List<String> urls) {
        if (urls == null || urls.isEmpty()) {
            return List.of();
        }
        var ids = urls.stream().map(this::imageId).distinct().toList();
        if (ids.size() != urls.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Duplicate product images.");
        }
        if (!ownsImages(sellerId, ids)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product image not found.");
        }
        return List.copyOf(urls);
    }

    private String imageId(String url) {
        var match = IMAGE_PATH.matcher(url);
        if (!match.matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid product image URL.");
        }
        return match.group(1);
    }

    private boolean ownsImages(String sellerId, List<String> ids) {
        try {
            var owned = mediaClient.post().uri("/internal/images/ownership")
                    .header("X-User-Id", sellerId)
                    .body(ids)
                    .retrieve()
                    .body(Boolean.class);
            return Boolean.TRUE.equals(owned);
        } catch (RestClientException | IllegalStateException error) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Media service unavailable.", error);
        }
    }
}
