package com.tiffinflow.auth.controller;

import com.tiffinflow.auth.dto.AdminLoginRequest;
import com.tiffinflow.auth.dto.AuthResponse;
import com.tiffinflow.auth.dto.CustomerLoginRequest;
import com.tiffinflow.auth.service.AuthService;
import com.tiffinflow.auth.service.LoginResult;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.tiffinflow.auth.service.JwtService;
import com.tiffinflow.auth.service.RefreshTokenRotation;
import com.tiffinflow.auth.service.RefreshTokenService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.web.csrf.CsrfToken;
import java.util.Map;
import com.tiffinflow.auth.dto.CustomerRegistrationRequest;
import com.tiffinflow.auth.dto.CustomerRegistrationResponse;
import com.tiffinflow.auth.service.CustomerRegistrationService;
import com.tiffinflow.auth.dto.AdminRegistrationRequest;
import com.tiffinflow.auth.dto.AdminRegistrationResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final RefreshTokenService refreshTokenService;
    private final JwtService jwtService;
    private final CustomerRegistrationService customerRegistrationService;

    private static final long REFRESH_TOKEN_MAX_AGE_SECONDS =
            30L * 24 * 60 * 60;

    private final AuthService authService;

    public AuthController(
            AuthService authService,
            RefreshTokenService refreshTokenService,
            JwtService jwtService,
            CustomerRegistrationService customerRegistrationService
    ) {
        this.authService = authService;
        this.refreshTokenService = refreshTokenService;
        this.jwtService = jwtService;
        this.customerRegistrationService = customerRegistrationService;
    }

    @PostMapping("/customer/register")
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerRegistrationResponse registerCustomer(
            @Valid @RequestBody CustomerRegistrationRequest request
    ) {
        return customerRegistrationService.register(request);
    }

    @PostMapping("/admin/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AdminRegistrationResponse registerAdmin(
            @Valid @RequestBody AdminRegistrationRequest request) {

        return authService.registerAdmin(request);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @CookieValue(name = "tiffinflow_refresh", required = false)
            String refreshToken
    ) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Refresh token is missing"
            );
        }

        RefreshTokenRotation rotation =
                refreshTokenService.rotateRefreshTokenAtomically(refreshToken);

        Long userId;
        String displayName;
        String role;

        if (rotation.customer() != null) {
            userId = rotation.customer().getId();
            displayName = rotation.customer().getFullName();
            role = "CUSTOMER";
        } else {
            userId = rotation.admin().getId();
            displayName = rotation.admin().getUsername();
            role = "ADMIN";
        }

        String accessToken = jwtService.generateAccessToken(
                userId,
                displayName,
                role
        );

        AuthResponse response = new AuthResponse(
                userId,
                displayName,
                role,
                accessToken,
                "Bearer",
                900
        );

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.SET_COOKIE,
                        createRefreshCookie(rotation.rawToken()).toString()
                )
                .body(response);
    }

    @GetMapping("/csrf")
    public ResponseEntity<Map<String, String>> csrf(CsrfToken csrfToken) {
        return ResponseEntity.ok(
                Map.of("token", csrfToken.getToken())
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = "tiffinflow_refresh", required = false)
            String refreshToken
    ) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            refreshTokenService.revokeRefreshTokenByRawValue(refreshToken);
        }

        ResponseCookie clearCookie = ResponseCookie
                .from("tiffinflow_refresh", "")
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .path("/api/v1/auth")
                .maxAge(0)
                .build();

        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, clearCookie.toString())
                .build();
    }

    @PostMapping("/customer/login")
    public ResponseEntity<AuthResponse> customerLogin(
            @Valid @RequestBody CustomerLoginRequest request) {

        LoginResult result = authService.customerLogin(request);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.SET_COOKIE,
                        createRefreshCookie(result.refreshToken()).toString()
                )
                .body(result.authResponse());
    }

    @PostMapping("/admin/login")
    public ResponseEntity<AuthResponse> adminLogin(
            @Valid @RequestBody AdminLoginRequest request) {

        LoginResult result = authService.adminLogin(request);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.SET_COOKIE,
                        createRefreshCookie(result.refreshToken()).toString()
                )
                .body(result.authResponse());
    }

    private ResponseCookie createRefreshCookie(String refreshToken) {
        return ResponseCookie.from("tiffinflow_refresh", refreshToken)
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .path("/api/v1/auth")
                .maxAge(REFRESH_TOKEN_MAX_AGE_SECONDS)
                .build();
    }
}