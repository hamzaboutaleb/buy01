package com.buy01.user.model;

import java.util.Locale;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("users")
public record UserAccount(
        @Id String id,
        String name,
        @Indexed(name = "users_email_unique", unique = true) String email,
        String passwordHash,
        UserRole role,
        String avatarUrl) {
    public static String normalizeEmail(String email) {
        return email.toLowerCase(Locale.ROOT);
    }
}
