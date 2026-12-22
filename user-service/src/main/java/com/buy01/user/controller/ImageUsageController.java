package com.buy01.user.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.buy01.user.repository.UserAccountRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
class ImageUsageController {

    private final UserAccountRepository accounts;

    @GetMapping("/internal/images/usage")
    boolean usesImage(@RequestHeader("X-User-Id") String userId, @RequestParam String url) {
        return accounts.existsByIdAndAvatarUrl(userId, url);
    }
}
