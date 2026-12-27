
package com.tiffinflow.billing.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record PaymentResponse(
        Long paymentId,
        Long customerId,
        BigDecimal amount,
        String paymentMethod,
        OffsetDateTime paymentDate,
        List<AllocationDetails> allocations
) {

    public record AllocationDetails(
            Long billId,
            String billingPeriod,
            BigDecimal allocatedAmount,
            BigDecimal outstandingAfterPayment
    ) {
    }
}
