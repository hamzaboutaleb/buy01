package com.buy01.media.services;

import java.util.UUID;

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

    public Image upload(String sellerId, MultipartFile file) {
        var bytes = validator.validate(file);
        var image = new Image(UUID.randomUUID().toString(), sellerId, file.getContentType());
        storage.upload(image, bytes);
        try {
            return images.insert(image);
        } catch (RuntimeException failure) {
            storage.delete(image.id());
            throw failure;
        }
    }

    public Image find(String id) {
        return images.findById(id).orElseThrow(this::notFound);
    }

    public byte[] download(Image image) {
        return storage.download(image.id());
    }

    public void delete(String id, String sellerId) {
        var image = images.findByIdAndSellerId(id, sellerId).orElseThrow(this::notFound);
        storage.delete(image.id());
        images.delete(image);
    }

    private ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found.");
    }
}
