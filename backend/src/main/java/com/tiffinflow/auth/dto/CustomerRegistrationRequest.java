package com.tiffinflow.auth.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CustomerRegistrationRequest(

        @NotBlank(message = "Full name is required")
        @Size(max = 100, message = "Full name cannot exceed 100 characters")
        String fullName,

        @NotBlank(message = "Mobile number is required")
        @Pattern(
                regexp = "^[6-9][0-9]{9}$",
                message = "Enter a valid 10-digit mobile number"
        )
        String mobileNumber,

        @NotBlank(message = "PIN is required")
        @Pattern(
                regexp = "^[0-9]{4}$",
                message = "PIN must contain exactly 4 digits"
        )
        String pin,

        @NotBlank(message = "Flat number is required")
        @Size(max = 20, message = "Flat number cannot exceed 20 characters")
        String flatNumber,

        @AssertTrue(message = "Consent must be accepted to register")
        boolean consentAccepted

) {}