package com.buy01.user.config;

import jakarta.validation.constraints.NotNull;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.core.io.Resource;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("buy01.jwt")
record JwtKeyProperties(
        @NotNull Resource publicKeyLocation,
        @NotNull Resource privateKeyLocation
) {}
