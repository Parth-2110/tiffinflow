
package com.tiffinflow.billing.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record PaymentHistoryResponse(
        Long paymentId,
        BigDecimal amount,
        String paymentMethod,
        OffsetDateTime paymentDate,
        String referenceNumber,
        String notes,
        List<AllocationDetails> allocations
) {

    public record AllocationDetails(
            Long billId,
            String billingPeriod,
            BigDecimal allocatedAmount
    ) {
    }
}
