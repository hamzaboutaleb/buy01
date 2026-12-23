package com.buy01.media.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.buy01.media.services.ImageService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
class SellerImagesController {

    private final ImageService images;

    @DeleteMapping("/internal/images")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteSellerImages(@RequestHeader("X-User-Id") String sellerId) {
        images.deleteAll(sellerId);
    }
}
