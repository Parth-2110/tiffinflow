
package com.tiffinflow.auth.integration;

import com.tiffinflow.auth.service.AuthException;
import com.tiffinflow.auth.service.RefreshTokenRotation;
import com.tiffinflow.auth.service.RefreshTokenService;
import com.tiffinflow.customer.Customer;
import com.tiffinflow.customer.CustomerRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;

import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.ConcurrentLinkedQueue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Testcontainers
@TestPropertySource(properties = {
        "spring.datasource.driver-class-name=org.postgresql.Driver",
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.flyway.enabled=true",
        "tiffinflow.security.access-token-expiration=900",
        "tiffinflow.security.refresh-token-expiration=2592000"
})
class RefreshTokenConcurrencyTest {

    @Container
    static final PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:18.7")
                    .withDatabaseName("tiffinflow_test")
                    .withUsername("test")
                    .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("tiffinflow.security.jwt-secret",
                () -> "MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE=");
    }

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void onlyOneConcurrentRefreshRequestShouldSucceed() throws Exception {

        // Create a customer for this test.
        Customer customer = new Customer();
        customer.setFullName("Concurrency Test Customer");
        customer.setMobileNumber(
                "9" + String.format("%09d",
                        Math.floorMod(System.nanoTime(), 1_000_000_000L))
        );
        customer.setPinHash("test-hash");
        customer.setFlatNumber("TEST-LOCK");
        customer.setActive(true);
        customer.setConsentAcceptedAt(
                OffsetDateTime.now(ZoneOffset.UTC)
        );
        customer.setConsentNoticeVersion("TEST");

        customer = customerRepository.saveAndFlush(customer);

        // Create the original refresh token.
        String originalToken =
                refreshTokenService.createCustomerRefreshToken(customer);

        OffsetDateTime expiry = jdbcTemplate.queryForObject(
                """
                SELECT expires_at
                FROM refresh_token
                WHERE customer_id = ?
                ORDER BY id DESC
                LIMIT 1
                """,
                (rs, rowNum) -> rs.getObject(
                        "expires_at",
                        OffsetDateTime.class
                ),
                customer.getId()
        );

        assertTrue(
                expiry.isAfter(OffsetDateTime.now(ZoneOffset.UTC)),
                "New refresh token must expire in the future. Stored expiry: "
                        + expiry
        );

        assertTrue(
                expiry.isAfter(OffsetDateTime.now(ZoneOffset.UTC).plusDays(29)),
                "New refresh token should have approximately 30 days of validity"
        );

        AtomicInteger successCount = new AtomicInteger();
        AtomicInteger rejectedCount = new AtomicInteger();
        ConcurrentLinkedQueue<String> rejectionReasons =
                new ConcurrentLinkedQueue<>();
        AtomicReference<Throwable> unexpectedFailure =
                new AtomicReference<>();

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            Runnable refreshAttempt = () -> {
                ready.countDown();

                try {
                    start.await();

                    RefreshTokenRotation rotation =
                            refreshTokenService
                                    .rotateRefreshTokenAtomically(originalToken);

                    if (rotation != null) {
                        successCount.incrementAndGet();
                    }

                } catch (AuthException exception) {
                    rejectedCount.incrementAndGet();
                    rejectionReasons.add(exception.getMessage());

                } catch (Throwable exception) {
                    unexpectedFailure.compareAndSet(null, exception);
                }
            };

            Future<?> firstRequest = executor.submit(refreshAttempt);
            Future<?> secondRequest = executor.submit(refreshAttempt);

            // Wait until both threads are ready.
            assertTrue(ready.await(10, TimeUnit.SECONDS));

            // Release both requests together.
            start.countDown();

            firstRequest.get(30, TimeUnit.SECONDS);
            secondRequest.get(30, TimeUnit.SECONDS);

        } finally {
            executor.shutdownNow();
        }

        assertNull(unexpectedFailure.get(),
                "Unexpected failure during concurrent refresh");

        assertEquals(1, successCount.get(),
                "Exactly one refresh request should succeed. Rejection reasons: "
                        + rejectionReasons);

        assertEquals(1, rejectedCount.get(),
                "Exactly one refresh request should be rejected");

        // The original token must now be revoked.
        Integer tokenCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM refresh_token WHERE customer_id = ?",
                Integer.class,
                customer.getId()
        );

        // One original token + exactly one replacement token.
        assertEquals(2, tokenCount);
    }
}
