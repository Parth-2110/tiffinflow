package com.tiffinflow.auth.service;

import com.tiffinflow.admin.Admin;
import com.tiffinflow.customer.Customer;

public record RefreshTokenRotation(
        String rawToken,
        Customer customer,
        Admin admin
) {}