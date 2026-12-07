package com.buy01.media.services;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Locale;

import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.buy01.media.exception.InvalidImageException;

@Component
class ImageValidator {

    private static final int MAX_BYTES = 2 * 1024 * 1024;
    private static final long MAX_PIXELS = 16_000_000;

    byte[] validate(MultipartFile file) {
        if (file.isEmpty() || file.getSize() > MAX_BYTES) {
            throw new InvalidImageException("Choose a non-empty image up to 2 MB.");
        }
        validateFilename(file.getOriginalFilename());
        try {
            byte[] bytes = file.getBytes();
            validateContent(bytes, file.getContentType());
            return bytes;
        } catch (IOException | IllegalArgumentException ex) {
            throw new InvalidImageException("The image could not be decoded.");
        }
    }

    private void validateFilename(String name) {
        if (name == null || name.isBlank() || name.length() > 255 || name.contains("/")
                || name.contains("\\") || name.contains("..") || name.chars().anyMatch(Character::isISOControl)) {
            throw new InvalidImageException("Invalid image filename.");
        }
    }

    private void validateContent(byte[] bytes, String declaredType) throws IOException {
        try (var input = new MemoryCacheImageInputStream(new ByteArrayInputStream(bytes))) {
            var readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                throw new InvalidImageException("Unrecognized image data.");
            }
            var reader = readers.next();
            try {
                validateFormat(reader.getFormatName(), declaredType);
                reader.setInput(input, true, true);
                if ((long) reader.getWidth(0) * reader.getHeight(0) > MAX_PIXELS) {
                    throw new InvalidImageException("Image must be at most 16 megapixels.");
                }
                reader.read(0).flush();
            } finally {
                reader.dispose();
            }
        }
    }

    private void validateFormat(String format, String declaredType) {
        String detectedType = switch (format.toUpperCase(Locale.ROOT)) {
            case "JPEG" -> "image/jpeg";
            case "PNG" -> "image/png";
            default -> throw new InvalidImageException("Choose a JPEG or PNG image.");
        };
        if (!detectedType.equals(declaredType)) {
            throw new InvalidImageException("Image data does not match the declared type.");
        }
    }
}
