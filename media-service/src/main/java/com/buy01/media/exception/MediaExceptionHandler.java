package com.buy01.media.exception;

import org.springframework.core.annotation.Order;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MultipartException;

import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;

@Slf4j
@RestControllerAdvice
@Order(-1)
class MediaExceptionHandler {

    @ExceptionHandler(InvalidImageException.class)
    ProblemDetail invalidImage(InvalidImageException error) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, error.getMessage());
    }

    @ExceptionHandler(MultipartException.class)
    ProblemDetail invalidUpload() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Upload an image up to 2 MB.");
    }

    @ExceptionHandler(NoSuchKeyException.class)
    ProblemDetail missingImage() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Image not found.");
    }

    @ExceptionHandler({SdkException.class, DataAccessException.class})
    ProblemDetail storageUnavailable(Exception error) {
        log.error("Media storage request failed", error);
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, "Image storage unavailable.");
    }
}
