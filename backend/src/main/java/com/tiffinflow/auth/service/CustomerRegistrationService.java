package com.tiffinflow.auth.service;

import com.tiffinflow.auth.dto.CustomerRegistrationRequest;
import com.tiffinflow.auth.dto.CustomerRegistrationResponse;
import com.tiffinflow.customer.Customer;
import com.tiffinflow.customer.CustomerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Service
public class CustomerRegistrationService {

    private static final String CONSENT_NOTICE_VERSION = "1.0";

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomerRegistrationService(
            CustomerRepository customerRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public CustomerRegistrationResponse register(
            CustomerRegistrationRequest request
    ) {
        String mobileNumber = request.mobileNumber().trim();

        if (customerRepository.existsByMobileNumber(mobileNumber)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A customer with this mobile number already exists"
            );
        }

        Customer customer = new Customer();
        customer.setFullName(request.fullName().trim());
        customer.setMobileNumber(mobileNumber);
        customer.setPinHash(passwordEncoder.encode(request.pin()));
        customer.setFlatNumber(request.flatNumber().trim());
        customer.setActive(true);
        customer.setConsentAcceptedAt(
                OffsetDateTime.now(ZoneOffset.UTC)
        );
        customer.setConsentNoticeVersion(CONSENT_NOTICE_VERSION);

        Customer savedCustomer = customerRepository.save(customer);

        return new CustomerRegistrationResponse(
                savedCustomer.getId(),
                savedCustomer.getFullName(),
                savedCustomer.getMobileNumber(),
                savedCustomer.getFlatNumber()
        );
    }
}