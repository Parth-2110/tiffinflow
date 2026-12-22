
package com.tiffinflow.menu;

import com.tiffinflow.menu.entity.Menu;

import java.time.LocalDate;

public class DuplicateMenuException extends RuntimeException {

    public DuplicateMenuException(
            LocalDate menuDate,
            Menu.MealSlot mealSlot
    ) {
        super(
                "A " + mealSlot + " menu already exists for " + menuDate
        );
    }
}
