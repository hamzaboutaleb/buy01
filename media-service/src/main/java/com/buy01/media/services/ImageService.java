package com.buy01.media.services;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.buy01.media.model.Image;
import com.buy01.media.repository.ImageRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ImageService {

    private final ImageRepository images;
    private final ImageValidator validator;
    private final ImageStorage storage;
    private final ImageUsage usage;

    public Image upload(String sellerId, MultipartFile file) {
        var bytes = validator.validate(file);
        var image =
                new Image(
                        UUID.randomUUID().toString(),
                        sellerId,
                        file.getContentType(),
                        Instant.now());
        storage.upload(image, bytes);
        try {
            return images.insert(image);
        } catch (RuntimeException failure) {
            storage.delete(image.id());
            throw failure;
        }
    }

    public Slice<Image> findSellerPage(String sellerId, int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Page must be non-negative and size must be 1 to 100.");
        }
        return images.findBySellerIdOrderByCreatedAtDescIdDesc(
                sellerId, PageRequest.of(page, size));
    }

    public Image find(String id) {
        return images.findById(id).orElseThrow(this::notFound);
    }

    public byte[] download(Image image) {
        return storage.download(image.id());
    }

    public void delete(String id, String sellerId) {
        var image = images.findByIdAndSellerId(id, sellerId).orElseThrow(this::notFound);
        usage.requireUnused(sellerId, image.url());
        delete(image);
    }

    public void deleteAll(String sellerId) {
        images.findBySellerId(sellerId).forEach(this::delete);
    }

    private void delete(Image image) {
        storage.delete(image.id());
        images.delete(image);
    }

    private ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found.");
    }
}
