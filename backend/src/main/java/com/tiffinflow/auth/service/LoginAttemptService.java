package com.tiffinflow.auth.service;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginAttemptService {

    private static final int MAX_ATTEMPTS = 5;
    private static final Duration LOCKOUT_DURATION =
            Duration.ofMinutes(15);

    private final Map<String, AttemptRecord> attempts =
            new ConcurrentHashMap<>();

    public void checkBlocked(String accountKey) {
        AttemptRecord record = attempts.get(accountKey);

        if (record == null || record.lockedUntil == null) {
            return;
        }

        if (Instant.now().isBefore(record.lockedUntil)) {
            throw new AuthException(
                    "Too many failed login attempts. Try again later."
            );
        }

        attempts.remove(accountKey);
    }

    public void recordFailedAttempt(String accountKey) {
        AttemptRecord record = attempts.computeIfAbsent(
                accountKey,
                key -> new AttemptRecord()
        );

        synchronized (record) {
            record.failedAttempts++;

            if (record.failedAttempts >= MAX_ATTEMPTS) {
                record.lockedUntil = Instant.now()
                        .plus(LOCKOUT_DURATION);
            }
        }
    }

    public void recordSuccessfulLogin(String accountKey) {
        attempts.remove(accountKey);
    }

    private static class AttemptRecord {
        private int failedAttempts;
        private Instant lockedUntil;
    }
}