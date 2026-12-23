package com.buy01.user.controller;

import com.buy01.user.dto.ProfileResponse;
import com.buy01.user.dto.UpdateProfileRequest;
import com.buy01.user.services.ProfileService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/me")
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class ProfileController {

    private final ProfileService profile;

    @GetMapping
    ProfileResponse me(@RequestHeader(name = "X-User-Id", required = false) String userId) {
        return profile.getProfile(requireIdentity(userId));
    }

    @PutMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    ProfileResponse updateDetails(
            @RequestHeader(name = "X-User-Id", required = false) String userId,
            @Valid @RequestBody UpdateProfileRequest request) {
        return profile.updateDetails(requireIdentity(userId), request);
    }

    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ProfileResponse updateAvatar(
            @RequestHeader(name = "X-User-Id", required = false) String userId,
            @RequestPart("avatar") MultipartFile avatar) {
        return profile.updateAvatar(requireIdentity(userId), avatar);
    }

    @DeleteMapping
    ResponseEntity<Void> deleteAccount(
            @RequestHeader(name = "X-User-Id", required = false) String userId) {
        profile.deleteAccount(requireIdentity(userId));
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/avatar")
    ProfileResponse removeAvatar(
            @RequestHeader(name = "X-User-Id", required = false) String userId) {
        return profile.removeAvatar(requireIdentity(userId));
    }

    private String requireIdentity(String userId) {
        if (!StringUtils.hasText(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Authenticated user identity is required.");
        }
        return userId;
    }
}
