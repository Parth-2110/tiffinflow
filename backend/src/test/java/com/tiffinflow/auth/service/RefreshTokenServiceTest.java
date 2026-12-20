
package com.tiffinflow.auth.service;

import com.tiffinflow.auth.entity.RefreshToken;
import com.tiffinflow.auth.repository.RefreshTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import com.tiffinflow.customer.Customer;
import com.tiffinflow.admin.Admin;


class RefreshTokenServiceTest {

    private RefreshTokenRepository refreshTokenRepository;
    private RefreshTokenService refreshTokenService;

    @BeforeEach
    void setUp() {
        refreshTokenRepository = mock(RefreshTokenRepository.class);

        refreshTokenService = new RefreshTokenService(
                refreshTokenRepository,
                null
        );
    }

    @Test
    void shouldRejectRevokedRefreshToken() {

        String rawToken = "test-refresh-token";

        RefreshToken revokedToken = new RefreshToken();
        revokedToken.setRevokedAt(
                OffsetDateTime.now(ZoneOffset.UTC)
        );

        // Calculate the SHA-256 hash expected by the repository.
        String tokenHash = ReflectionTestUtils.invokeMethod(
                refreshTokenService,
                "hashToken",
                rawToken
        );

        when(refreshTokenRepository.findByTokenHashForUpdate(tokenHash))
                .thenReturn(Optional.of(revokedToken));

        assertThrows(
                AuthException.class,
                () -> refreshTokenService
                        .rotateRefreshTokenAtomically(rawToken)
        );

        // A revoked token must never produce a replacement token.
        verify(refreshTokenRepository, never()).save(any());
    }


    @Test
    void shouldRejectExpiredRefreshToken() {

        String rawToken = "test-expired-refresh-token";

        RefreshToken expiredToken = new RefreshToken();

        // Set expiry to one minute ago.
        expiredToken.setExpiresAt(
                OffsetDateTime.now(ZoneOffset.UTC).minusMinutes(1)
        );

        String tokenHash = ReflectionTestUtils.invokeMethod(
                refreshTokenService,
                "hashToken",
                rawToken
        );

        when(refreshTokenRepository.findByTokenHashForUpdate(tokenHash))
                .thenReturn(Optional.of(expiredToken));

        assertThrows(
                AuthException.class,
                () -> refreshTokenService
                        .rotateRefreshTokenAtomically(rawToken)
        );

        // An expired token must not create a replacement.
        verify(refreshTokenRepository, never()).save(any());
    }


    @Test
    void shouldRejectInvalidRefreshToken() {

        String rawToken = "test-invalid-refresh-token";

        String tokenHash = ReflectionTestUtils.invokeMethod(
                refreshTokenService,
                "hashToken",
                rawToken
        );

        when(refreshTokenRepository.findByTokenHashForUpdate(tokenHash))
                .thenReturn(Optional.empty());

        assertThrows(
                AuthException.class,
                () -> refreshTokenService
                        .rotateRefreshTokenAtomically(rawToken)
        );

        // An invalid token must never create a replacement.
        verify(refreshTokenRepository, never()).save(any());
    }


    @Test
    void shouldRejectRefreshTokenForInactiveCustomer() {

        String rawToken = "test-inactive-customer-token";

        Customer inactiveCustomer = new Customer();
        inactiveCustomer.setActive(false);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setCustomer(inactiveCustomer);
        refreshToken.setExpiresAt(
                OffsetDateTime.now(ZoneOffset.UTC).plusMinutes(10)
        );

        String tokenHash = ReflectionTestUtils.invokeMethod(
                refreshTokenService,
                "hashToken",
                rawToken
        );

        when(refreshTokenRepository.findByTokenHashForUpdate(tokenHash))
                .thenReturn(Optional.of(refreshToken));

        assertThrows(
                AuthException.class,
                () -> refreshTokenService
                        .rotateRefreshTokenAtomically(rawToken)
        );

        verify(refreshTokenRepository, never()).save(any());
    }


    @Test
    void shouldRejectRefreshTokenForInactiveAdmin() {

        String rawToken = "test-inactive-admin-token";

        Admin inactiveAdmin = new Admin();
        inactiveAdmin.setActive(false);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setAdmin(inactiveAdmin);
        refreshToken.setExpiresAt(
                OffsetDateTime.now(ZoneOffset.UTC).plusMinutes(10)
        );

        String tokenHash = ReflectionTestUtils.invokeMethod(
                refreshTokenService,
                "hashToken",
                rawToken
        );

        when(refreshTokenRepository.findByTokenHashForUpdate(tokenHash))
                .thenReturn(Optional.of(refreshToken));

        assertThrows(
                AuthException.class,
                () -> refreshTokenService
                        .rotateRefreshTokenAtomically(rawToken)
        );

        verify(refreshTokenRepository, never()).save(any());
    }


}
