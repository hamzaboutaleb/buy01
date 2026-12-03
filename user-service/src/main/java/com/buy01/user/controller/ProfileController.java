package com.buy01.user.controller;

import com.buy01.user.dto.ProfileResponse;
import com.buy01.user.services.ProfileService;

import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class ProfileController {

    private final ProfileService profile;

    @GetMapping("/me")
    ProfileResponse me(@RequestHeader(name = "X-User-Id", required = false) String userId) {
        if (!StringUtils.hasText(userId)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated user identity is required.");
        }
        return profile.getProfile(userId);
    }
}
