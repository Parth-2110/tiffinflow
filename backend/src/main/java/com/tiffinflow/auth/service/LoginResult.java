package com.tiffinflow.auth.service;

import com.tiffinflow.auth.dto.AuthResponse;

public record LoginResult(
        AuthResponse authResponse,
        String refreshToken
) {}