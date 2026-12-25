package com.tiffinflow.auth.dto;

public record CustomerRegistrationResponse(
        Long customerId,
        String fullName,
        String mobileNumber,
        String flatNumber
) {}