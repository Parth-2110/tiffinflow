
package com.tiffinflow.billing.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public record BillDetailsResponse(
        Long billId,
        Long customerId,
        LocalDate periodStart,
        LocalDate periodEnd,
        BigDecimal totalAmount,
        BigDecimal paidAmount,
        BigDecimal outstandingAmount,
        List<IncludedOrder> orders,
        List<PaymentDetails> payments
) {
    public record IncludedOrder(
            Long orderId,
            LocalDate menuDate,
            BigDecimal orderAmount
    ) {
    }

    public record PaymentDetails(
            Long paymentId,
            BigDecimal allocatedAmount,
            String paymentMethod,
            OffsetDateTime paymentDate,
            String referenceNumber
    ) {
    }
}
