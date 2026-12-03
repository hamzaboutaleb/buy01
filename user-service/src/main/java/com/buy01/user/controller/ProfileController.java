package com.buy01.user.controller;

import com.buy01.user.dto.ProfileResponse;
import com.buy01.user.services.ProfileService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class ProfileController {

    private final ProfileService profile;

    @GetMapping("/me")
    ProfileResponse me(@AuthenticationPrincipal Jwt jwt) {
        return profile.getProfile(jwt.getSubject());
    }
}
