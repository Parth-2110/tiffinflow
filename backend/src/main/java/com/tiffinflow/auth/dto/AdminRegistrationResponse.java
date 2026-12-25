
package com.tiffinflow.auth.dto;

public record AdminRegistrationResponse(
        Long adminId,
        String username,
        boolean active
) {}
