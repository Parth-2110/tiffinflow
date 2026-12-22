
package com.tiffinflow.menu.dto;

import com.tiffinflow.menu.entity.Menu;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record MenuRequest(

        @NotNull(message = "Menu date is required")
        LocalDate menuDate,

        @NotNull(message = "Meal slot is required")
        Menu.MealSlot mealSlot

) {
}
