package com.buy01.user.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("users")
public record UserAccount(
        @Id String id,
        @Indexed(name = "users_email_unique", unique = true) String email,
        String passwordHash,
        UserRole role
) {}
