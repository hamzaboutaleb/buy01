package com.buy01.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegistrationRequest(
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(min = 8, max = MAX_PASSWORD_BYTES) String password,
        @NotBlank @Pattern(regexp = "CLIENT|SELLER", message = "must be CLIENT or SELLER") String role
) {
    public static final int MAX_PASSWORD_BYTES = 72;
}
