
package com.tiffinflow.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CustomerLoginRequest(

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
        String pin

) {}
