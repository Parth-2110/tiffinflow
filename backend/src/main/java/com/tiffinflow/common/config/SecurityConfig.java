
package com.tiffinflow.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("role");
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter jwtAuthenticationConverter =
                new JwtAuthenticationConverter();

        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(
                authoritiesConverter
        );

        CookieCsrfTokenRepository csrfTokenRepository =
                CookieCsrfTokenRepository.withHttpOnlyFalse();

        CsrfTokenRequestAttributeHandler csrfTokenRequestHandler =
                new CsrfTokenRequestAttributeHandler();

        http
                .csrf(csrf -> csrf
                        .csrfTokenRepository(csrfTokenRepository)
                        .csrfTokenRequestHandler(csrfTokenRequestHandler)
                )

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                "/api/v1/health",
                                "/api/v1/auth/csrf",
                                "/api/v1/auth/customer/login",
                                "/api/v1/auth/customer/register",
                                "/api/v1/auth/admin/login",
                                "/api/v1/auth/refresh",
                                "/api/v1/auth/logout"
                        ).permitAll()

                        // Catalogue: customers and admins can view.
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/catalog/items",
                                "/api/v1/catalog/items/*"
                        ).hasAnyRole("CUSTOMER", "ADMIN")

                        // Catalogue modifications: admin only.
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/catalog/items"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/v1/catalog/items/*"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/v1/catalog/items/*/deactivate"
                        ).hasRole("ADMIN")


                        // Daily Sabji viewing: customers and admins.
                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/v1/menus/*/sabjis"
                                ).hasAnyRole("CUSTOMER", "ADMIN")

                        // Daily Sabji management: admin only.
                                .requestMatchers(
                                        HttpMethod.POST,
                                        "/api/v1/menus/*/sabjis"
                                ).hasRole("ADMIN")

                                .requestMatchers(
                                        HttpMethod.PATCH,
                                        "/api/v1/menus/*/sabjis/*"
                                ).hasRole("ADMIN")


                                // Menu viewing: customers and admins.
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/menus",
                                "/api/v1/menus/*",
                                "/api/v1/menus/*/items"
                        ).hasAnyRole("CUSTOMER", "ADMIN")

                        // Menu creation and modifications: admin only.
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/menus",
                                "/api/v1/menus/*/items"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/v1/menus/*/order-acceptance",
                                "/api/v1/menus/*/items/*/availability"
                        ).hasRole("ADMIN")

                                // Order creation: customers only.
                                .requestMatchers(
                                        HttpMethod.POST,
                                        "/api/v1/orders"
                                ).hasRole("CUSTOMER")

                                // Order cancellation: customers and admins.
                                .requestMatchers(
                                        HttpMethod.PATCH,
                                        "/api/v1/orders/*/cancel"
                                ).hasAnyRole("CUSTOMER", "ADMIN")

                                // Order delivery confirmation: admin only.
                                .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/v1/orders/*/deliver"
                                ).hasRole("ADMIN")

                                .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/billing/**"
                                ).hasRole("ADMIN")

                                // Kitchen operations: admin only.
                                .requestMatchers(
                                "/api/v1/kitchen",
                                "/api/v1/kitchen/**"
                                ).hasRole("ADMIN")

                                // Order retrieval: customers only.
                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/v1/orders",
                                        "/api/v1/orders/*"
                                ).hasRole("CUSTOMER")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/auth/admin/register"
                        ).hasRole("ADMIN")

                        .anyRequest().authenticated()
                )

                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(
                                        jwtAuthenticationConverter
                                )
                        )
                );

        return http.build();
    }
}
