package com.buy01.user.dto;

public record LoginResponse(String accessToken, String tokenType, long expiresIn) {}
