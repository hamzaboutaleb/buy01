package com.buy01.media.controller;

import java.net.URI;
import java.time.Duration;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.buy01.media.dto.ImageResponse;
import com.buy01.media.services.ImageService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/media/images")
@RequiredArgsConstructor
public class ImageController {

    private final ImageService images;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<ImageResponse> upload(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Role", required = false) String role,
            @RequestPart("file") MultipartFile file) {
        requireSeller(userId, role);
        var image = images.upload(userId, file);
        String url = "/media/images/" + image.id();
        return ResponseEntity.created(URI.create(url)).body(new ImageResponse(image.id(), url));
    }

    @GetMapping("/{id}")
    ResponseEntity<byte[]> download(@PathVariable String id) {
        var image = images.find(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.contentType()))
                .header("X-Content-Type-Options", "nosniff")
                .cacheControl(CacheControl.maxAge(Duration.ofMinutes(5)).cachePublic())
                .eTag(image.id())
                .body(images.download(image));
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(
            @PathVariable String id,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Role", required = false) String role) {
        requireSeller(userId, role);
        images.delete(id, userId);
        return ResponseEntity.noContent().build();
    }

    private void requireSeller(String userId, String role) {
        if (userId == null || userId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sign in to manage images.");
        }
        if (!"SELLER".equals(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Seller account required.");
        }
    }
}
