package com.buy01.user.dto;

import com.buy01.user.model.UserRole;

public record ProfileResponse(
        String id, String name, String email, UserRole role, String avatarUrl) {}
