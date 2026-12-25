package com.tiffinflow.auth.service;

import com.tiffinflow.admin.Admin;
import com.tiffinflow.admin.AdminRepository;
import com.tiffinflow.auth.dto.AdminLoginRequest;
import com.tiffinflow.auth.dto.AuthResponse;
import com.tiffinflow.auth.dto.CustomerLoginRequest;
import com.tiffinflow.customer.Customer;
import com.tiffinflow.customer.CustomerRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.tiffinflow.auth.dto.AdminRegistrationRequest;
import com.tiffinflow.auth.dto.AdminRegistrationResponse;

@Service
public class AuthService {

    private final CustomerRepository customerRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final LoginAttemptService loginAttemptService;

    public AuthService(
            CustomerRepository customerRepository,
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            RefreshTokenService refreshTokenService,
            LoginAttemptService loginAttemptService
    ) {
        this.customerRepository = customerRepository;
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.loginAttemptService = loginAttemptService;
    }

    @Transactional
    public LoginResult customerLogin(CustomerLoginRequest request) {

        String mobileNumber = request.mobileNumber().trim();
        String accountKey = "CUSTOMER:" + mobileNumber;

        loginAttemptService.checkBlocked(accountKey);

        Customer customer = customerRepository
                .findByMobileNumber(mobileNumber)
                .orElseThrow(() -> {
                    loginAttemptService.recordFailedAttempt(accountKey);
                    return new AuthException("Invalid mobile number or PIN");
                });

        if (!customer.isActive()) {
            throw new AuthException("Account is inactive");
        }

        if (!passwordEncoder.matches(request.pin(), customer.getPinHash())) {
            loginAttemptService.recordFailedAttempt(accountKey);
            throw new AuthException("Invalid mobile number or PIN");
        }

        loginAttemptService.recordSuccessfulLogin(accountKey);

        String accessToken = jwtService.generateAccessToken(
                customer.getId(),
                customer.getFullName(),
                "CUSTOMER"
        );

        String refreshToken =
                refreshTokenService.createCustomerRefreshToken(customer);

        return new LoginResult(
                new AuthResponse(
                        customer.getId(),
                        customer.getFullName(),
                        "CUSTOMER",
                        accessToken,
                        "Bearer",
                        900
                ),
                refreshToken
        );
    }

    @Transactional
    public AdminRegistrationResponse registerAdmin(AdminRegistrationRequest request) {

        String username = request.username().trim();

        if (adminRepository.existsByUsername(username)) {
            throw new AuthException("Admin username already exists");
        }

        Admin admin = new Admin();
        admin.setUsername(username);
        admin.setPasswordHash(passwordEncoder.encode(request.password()));
        admin.setActive(true);

        Admin savedAdmin = adminRepository.save(admin);

        return new AdminRegistrationResponse(
                savedAdmin.getId(),
                savedAdmin.getUsername(),
                savedAdmin.isActive()
        );
    }

    @Transactional
    public LoginResult adminLogin(AdminLoginRequest request) {

        String username = request.username().trim();
        String accountKey = "ADMIN:" + username;

        loginAttemptService.checkBlocked(accountKey);

        Admin admin = adminRepository
                .findByUsername(username)
                .orElseThrow(() -> {
                    loginAttemptService.recordFailedAttempt(accountKey);
                    return new AuthException("Invalid username or password");
                });

        if (!admin.isActive()) {
            throw new AuthException("Account is inactive");
        }

        if (!passwordEncoder.matches(
                request.password(),
                admin.getPasswordHash()
        )) {
            loginAttemptService.recordFailedAttempt(accountKey);
            throw new AuthException("Invalid username or password");
        }

        loginAttemptService.recordSuccessfulLogin(accountKey);

        String accessToken = jwtService.generateAccessToken(
                admin.getId(),
                admin.getUsername(),
                "ADMIN"
        );

        String refreshToken =
                refreshTokenService.createAdminRefreshToken(admin);

        return new LoginResult(
                new AuthResponse(
                        admin.getId(),
                        admin.getUsername(),
                        "ADMIN",
                        accessToken,
                        "Bearer",
                        900
                ),
                refreshToken
        );
    }
}