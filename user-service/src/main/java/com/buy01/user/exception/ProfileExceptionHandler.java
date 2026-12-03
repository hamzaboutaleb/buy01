package com.buy01.user.exception;

import com.buy01.user.controller.ProfileController;

import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice(assignableTypes = ProfileController.class)
class ProfileExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    ProblemDetail profileError(ResponseStatusException exception) {
        return exception.getBody();
    }

    @ExceptionHandler(DataAccessResourceFailureException.class)
    ProblemDetail databaseUnavailable() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, "Profile is temporarily unavailable.");
    }
}
