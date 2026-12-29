
package com.tiffinflow.kitchen.controller;

import com.tiffinflow.kitchen.dto.KitchenSummaryResponse;
import com.tiffinflow.kitchen.service.KitchenService;
import com.tiffinflow.menu.entity.Menu;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.tiffinflow.kitchen.dto.PackingListResponse;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/kitchen")
public class KitchenController {

    private final KitchenService kitchenService;

    public KitchenController(KitchenService kitchenService) {
        this.kitchenService = kitchenService;
    }

    @GetMapping("/daily-summary")
    public KitchenSummaryResponse getDailySummary(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date,

            @RequestParam
            Menu.MealSlot mealSlot
    ) {
        return kitchenService.getDailySummary(date, mealSlot);
    }


    @GetMapping("/packing-list")
    public PackingListResponse getPackingList(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date,

            @RequestParam
            Menu.MealSlot mealSlot
    ) {
        return kitchenService.getPackingList(date, mealSlot);
    }

}
