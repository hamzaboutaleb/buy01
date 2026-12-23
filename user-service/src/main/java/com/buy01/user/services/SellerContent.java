package com.buy01.user.services;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;

/** Removes what a seller stored in the other services. Safe to repeat after a failure. */
@Component
@RequiredArgsConstructor
class SellerContent {

    private final RestClient productRestClient;
    private final RestClient mediaRestClient;

    void deleteAll(String sellerId) {
        // Products first, so the catalog never shows a product whose images are gone.
        delete(productRestClient, "/internal/products", sellerId);
        delete(mediaRestClient, "/internal/images", sellerId);
    }

    private void delete(RestClient client, String path, String sellerId) {
        try {
            client.delete().uri(path).header("X-User-Id", sellerId).retrieve().toBodilessEntity();
        } catch (RestClientException | IllegalStateException error) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Could not delete the account. Please try again.",
                    error);
        }
    }
}
