package com.buy01.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Fields left out keep their current value. */
public record UpdateProfileRequest(
        @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") @Size(max = 100)
                String name,
        @Email @Size(min = 1, max = 254) String email) {}
