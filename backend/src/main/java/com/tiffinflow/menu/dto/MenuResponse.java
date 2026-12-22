
package com.tiffinflow.menu.dto;

import com.tiffinflow.menu.entity.Menu;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record MenuResponse(

        Long id,
        LocalDate menuDate,
        Menu.MealSlot mealSlot,
        boolean acceptingOrders,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt

) {
}
