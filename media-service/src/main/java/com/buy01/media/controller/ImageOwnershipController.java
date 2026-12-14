package com.buy01.media.controller;

import java.util.List;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.buy01.media.repository.ImageRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
class ImageOwnershipController {

    private final ImageRepository images;

    @PostMapping("/internal/images/ownership")
    boolean ownsImages(@RequestHeader("X-User-Id") String sellerId, @RequestBody List<String> ids) {
        return !ids.isEmpty() && ids.size() <= 8 && images.countBySellerIdAndIdIn(sellerId, ids) == ids.size();
    }
}
