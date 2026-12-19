package com.buy01.user.controller;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.buy01.user.dto.LoginRequest;
import com.buy01.user.dto.LoginResponse;
import com.buy01.user.dto.RegistrationRequest;
import com.buy01.user.dto.RegistrationResponse;
import com.buy01.user.model.UserRole;
import com.buy01.user.services.LoginService;
import com.buy01.user.services.RegistrationService;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class AuthController {

    private final RegistrationService registration;
    private final LoginService login;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    RegistrationResponse register(@Valid @RequestBody RegistrationRequest request) {
        var account =
                registration.register(
                        request.name(),
                        request.email(),
                        request.password(),
                        UserRole.valueOf(request.role()));
        return new RegistrationResponse(
                account.id(), account.name(), account.email(), account.role());
    }

    @PostMapping("/login")
    ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        var token = login.login(request.email(), request.password());
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(new LoginResponse(token.value(), "Bearer", token.expiresIn()));
    }
}
