package com.tiffinflow.auth.service;

import com.tiffinflow.admin.Admin;
import com.tiffinflow.auth.config.JwtProperties;
import com.tiffinflow.auth.entity.RefreshToken;
import com.tiffinflow.auth.repository.RefreshTokenRepository;
import com.tiffinflow.customer.Customer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Base64;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtProperties jwtProperties;
    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository,
            JwtProperties jwtProperties
    ) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtProperties = jwtProperties;
    }

    @Transactional
    public String createCustomerRefreshToken(Customer customer) {
        String rawToken = generateRawToken();

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setCustomer(customer);
        refreshToken.setTokenHash(hashToken(rawToken));
        refreshToken.setExpiresAt(
                OffsetDateTime.now(ZoneOffset.UTC)
                        .plusSeconds(jwtProperties.refreshTokenExpiration())
        );

        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }

    @Transactional
    public String createAdminRefreshToken(Admin admin) {
        String rawToken = generateRawToken();

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setAdmin(admin);
        refreshToken.setTokenHash(hashToken(rawToken));
        refreshToken.setExpiresAt(
                OffsetDateTime.now(ZoneOffset.UTC)
                        .plusSeconds(jwtProperties.refreshTokenExpiration())
        );

        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }

    @Transactional
    public RefreshToken validateRefreshToken(String rawToken) {
        String tokenHash = hashToken(rawToken);

        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() -> new AuthException(
                        "Invalid refresh token"
                ));

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        if (refreshToken.getRevokedAt() != null) {
            throw new AuthException("Refresh token has been revoked");
        }

        if (!refreshToken.getExpiresAt().isAfter(now)) {
            throw new AuthException("Refresh token has expired");
        }

        return refreshToken;
    }

    @Transactional
    public void revokeRefreshToken(RefreshToken refreshToken) {
        refreshToken.setRevokedAt(OffsetDateTime.now(ZoneOffset.UTC));
        refreshTokenRepository.save(refreshToken);
    }

    @Transactional
    public RefreshTokenRotation rotateRefreshTokenAtomically(String rawToken) {

        String tokenHash = hashToken(rawToken);

        RefreshToken oldToken = refreshTokenRepository
                .findByTokenHashForUpdate(tokenHash)
                .orElseThrow(() -> new AuthException(
                        "Invalid refresh token"
                ));

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        if (oldToken.getRevokedAt() != null) {
            throw new AuthException(
                    "Refresh token has been revoked"
            );
        }

        if (!oldToken.getExpiresAt().isAfter(now)) {
            throw new AuthException(
                    "Refresh token has expired"
            );
        }

        Customer customer = oldToken.getCustomer();
        Admin admin = oldToken.getAdmin();

        if (customer != null && !customer.isActive()) {
            throw new AuthException("Customer account is inactive");
        }

        if (admin != null && !admin.isActive()) {
            throw new AuthException("Admin account is inactive");
        }

        if ((customer == null) == (admin == null)) {
            throw new IllegalStateException(
                    "Refresh token must have exactly one owner"
            );
        }

        oldToken.setRevokedAt(now);
        refreshTokenRepository.save(oldToken);

        String newRawToken;

        if (customer != null) {
            newRawToken = createCustomerRefreshToken(customer);
        } else {
            newRawToken = createAdminRefreshToken(admin);
        }

        return new RefreshTokenRotation(newRawToken, customer, admin);
    }

    @Transactional
    public String rotateRefreshToken(RefreshToken oldToken) {
        // Revoke the old token first.
        revokeRefreshToken(oldToken);

        // Issue a replacement for the same account.
        if (oldToken.getCustomer() != null) {
            return createCustomerRefreshToken(oldToken.getCustomer());
        }

        if (oldToken.getAdmin() != null) {
            return createAdminRefreshToken(oldToken.getAdmin());
        }

        throw new IllegalStateException("Refresh token has no valid owner");
    }

    private String generateRawToken() {
        byte[] randomBytes = new byte[64];
        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    private String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    rawToken.getBytes(StandardCharsets.UTF_8)
            );

            return java.util.HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is unavailable",
                    exception
            );
        }
    }

    @Transactional
    public void revokeRefreshTokenByRawValue(String rawToken) {
        RefreshToken refreshToken = validateRefreshToken(rawToken);
        revokeRefreshToken(refreshToken);
    }
}