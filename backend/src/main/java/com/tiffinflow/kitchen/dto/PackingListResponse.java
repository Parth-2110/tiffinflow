
package com.tiffinflow.kitchen.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record PackingListResponse(
        LocalDate menuDate,
        String mealSlot,
        int totalOrders,
        List<CustomerPacking> customers
) {

    public record CustomerPacking(
            Long orderId,
            String customerName,
            String flatNumber,
            List<PackingItem> items,
            List<String> instructions
    ) {
    }

    public record PackingItem(
            String itemName,
            BigDecimal quantity
    ) {
    }
}
