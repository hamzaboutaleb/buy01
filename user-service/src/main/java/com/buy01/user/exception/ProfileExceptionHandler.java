package com.buy01.user.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import com.buy01.user.controller.ProfileController;

import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice(assignableTypes = ProfileController.class)
class ProfileExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail invalidFields(MethodArgumentNotValidException error) {
        Map<String, String> fields = new LinkedHashMap<>();
        error.getBindingResult()
                .getFieldErrors()
                .forEach(field -> fields.putIfAbsent(field.getField(), field.getDefaultMessage()));
        var problem =
                ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Invalid profile data.");
        problem.setProperty("fields", fields);
        return problem;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ProblemDetail invalidBody() {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "A valid JSON request body is required.");
    }

    @ExceptionHandler(DuplicateKeyException.class)
    ProblemDetail duplicateEmail() {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, "Email is already registered.");
    }

    @ExceptionHandler({MultipartException.class, MissingServletRequestPartException.class})
    ProblemDetail invalidAvatar() {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Provide an avatar image up to 2 MB.");
    }

    @ExceptionHandler(ResponseStatusException.class)
    ProblemDetail profileError(ResponseStatusException exception) {
        return exception.getBody();
    }

    @ExceptionHandler(DataAccessResourceFailureException.class)
    ProblemDetail databaseUnavailable() {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.SERVICE_UNAVAILABLE, "Profile is temporarily unavailable.");
    }
}
