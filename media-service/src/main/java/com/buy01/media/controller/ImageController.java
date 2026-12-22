package com.buy01.media.controller;

import java.net.URI;
import java.time.Duration;
import java.util.List;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.buy01.media.dto.ImageResponse;
import com.buy01.media.services.ImageService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class ImageController {

    private final ImageService images;

    @PostMapping(path = "/media/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<ImageResponse> upload(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Role", required = false) String role,
            @RequestPart("file") MultipartFile file) {
        requireSeller(userId, role);
        var image = ImageResponse.from(images.upload(userId, file));
        return ResponseEntity.created(URI.create(image.url())).body(image);
    }

    @GetMapping("/me/images")
    ResponseEntity<List<ImageResponse>> myImages(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Role", required = false) String role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        requireSeller(userId, role);
        var result = images.findSellerPage(userId, page, size).map(ImageResponse::from);
        return ResponseEntity.ok()
                .header("X-Has-Next", Boolean.toString(result.hasNext()))
                .body(result.getContent());
    }

    @GetMapping("/media/images/{id}")
    ResponseEntity<byte[]> download(@PathVariable String id) {
        var image = images.find(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.contentType()))
                .header("X-Content-Type-Options", "nosniff")
                .cacheControl(CacheControl.maxAge(Duration.ofMinutes(5)).cachePublic())
                .eTag(image.id())
                .body(images.download(image));
    }

    @DeleteMapping("/media/images/{id}")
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
