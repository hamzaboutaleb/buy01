package com.buy01.media.services;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class ImageUsage {

    private final RestClient serviceClient;

    void requireUnused(String sellerId, String url) {
        if (isUsedBy("product-service", sellerId, url)) {
            throw inUse("This image is used by one of your products.");
        }
        if (isUsedBy("user-service", sellerId, url)) {
            throw inUse("This image is your profile photo.");
        }
    }

    private boolean isUsedBy(String service, String sellerId, String url) {
        try {
            var used =
                    serviceClient
                            .get()
                            .uri("http://" + service + "/internal/images/usage?url={url}", url)
                            .header("X-User-Id", sellerId)
                            .retrieve()
                            .body(Boolean.class);
            // Without a clear "no", keep the image.
            return !Boolean.FALSE.equals(used);
        } catch (RestClientException | IllegalStateException error) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Could not check whether the image is in use.",
                    error);
        }
    }

    private ResponseStatusException inUse(String reason) {
        return new ResponseStatusException(HttpStatus.CONFLICT, reason);
    }
}
