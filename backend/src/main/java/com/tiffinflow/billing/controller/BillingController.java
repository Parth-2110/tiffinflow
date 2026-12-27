
package com.tiffinflow.billing.controller;

import com.tiffinflow.billing.entity.Bill;
import com.tiffinflow.billing.service.BillingService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/billing")
public class BillingController {

    private final BillingService billingService;

    public BillingController(BillingService billingService) {
        this.billingService = billingService;
    }

    // Generate or update a customer's monthly bill.
    @PostMapping("/customers/{customerId}/generate")
    public Bill generateMonthlyBill(
            @PathVariable Long customerId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate month
    ) {
        return billingService.generateMonthlyBill(
                customerId,
                month
        );
    }
}
