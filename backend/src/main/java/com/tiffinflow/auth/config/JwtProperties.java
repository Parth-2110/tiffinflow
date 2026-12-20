package com.tiffinflow.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "tiffinflow.security")
public record JwtProperties(
        long accessTokenExpiration,
        long refreshTokenExpiration,
        String jwtSecret
) {}