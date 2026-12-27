
package com.tiffinflow.billing.controller;

import com.tiffinflow.billing.dto.*;
import com.tiffinflow.billing.service.BillingService;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;

import java.time.YearMonth;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/billing")
public class PaymentController {

    private final BillingService billingService;

    public PaymentController(BillingService billingService) {
        this.billingService = billingService;
    }

    @PostMapping("/customers/{customerId}/payments")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse recordPayment(
            @PathVariable Long customerId,
            @Valid @RequestBody RecordPaymentRequest request
    ) {
        return billingService.recordPayment(customerId, request);
    }


    @GetMapping("/customers/{customerId}/payments")
    public List<PaymentHistoryResponse> getCustomerPaymentHistory(
            @PathVariable Long customerId) {

        return billingService.getCustomerPaymentHistory(customerId);
    }


    @GetMapping("/bills/{billId}")
    public BillDetailsResponse getBillDetails(
            @PathVariable Long billId) {

        return billingService.getBillDetails(billId);
    }


    @GetMapping("/reports/monthly-income")
    public MonthlyIncomeReportResponse getMonthlyIncomeReport(
            @RequestParam int year,
            @RequestParam int month
    ) {
        YearMonth reportMonth;

        try {
            reportMonth = YearMonth.of(year, month);
        } catch (java.time.DateTimeException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid report year or month"
            );
        }

        return billingService.getMonthlyIncomeReport(reportMonth);
    }

}
