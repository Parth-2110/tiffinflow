
package com.tiffinflow.billing.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MonthlyIncomeReportResponse(
        LocalDate periodStart,
        LocalDate periodEnd,
        BigDecimal deliveredOrderValue,
        BigDecimal totalCollected,
        BigDecimal cashCollected,
        BigDecimal upiCollected,
        BigDecimal otherCollected,
        long paymentCount,
        BigDecimal totalOutstanding
) {
}
