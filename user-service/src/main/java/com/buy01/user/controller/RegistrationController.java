package com.buy01.user.controller;

import java.nio.charset.StandardCharsets;

import com.buy01.user.dto.RegistrationRequest;
import com.buy01.user.dto.RegistrationResponse;
import com.buy01.user.model.UserRole;
import com.buy01.user.services.RegistrationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
class RegistrationController {

    private final RegistrationService registration;

    RegistrationController(RegistrationService registration) {
        this.registration = registration;
    }

    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    RegistrationResponse register(@Valid @RequestBody RegistrationRequest request) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > RegistrationRequest.MAX_PASSWORD_BYTES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password must be at most 72 UTF-8 bytes.");
        }

        var account = registration.register(request.email(), request.password(), UserRole.valueOf(request.role()));
        return new RegistrationResponse(account.id(), account.email(), account.role());
    }
}
