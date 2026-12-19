package com.buy01.user.dto;

import com.buy01.user.services.PasswordPolicy;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegistrationRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(min = 8, max = PasswordPolicy.MAX_UTF8_BYTES) String password,
        @NotBlank @Pattern(regexp = "CLIENT|SELLER", message = "must be CLIENT or SELLER")
                String role) {}
