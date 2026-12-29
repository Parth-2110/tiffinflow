
package com.tiffinflow.kitchen.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record KitchenSummaryResponse(
        LocalDate menuDate,
        String mealSlot,
        int totalOrders,
        List<FoodItemSummary> foodItems
) {

    public record FoodItemSummary(
            String itemName,
            BigDecimal totalQuantity
    ) {
    }
}
