
package com.tiffinflow.menu.controller;

import com.tiffinflow.menu.dto.MenuRequest;
import com.tiffinflow.menu.dto.MenuResponse;
import com.tiffinflow.menu.service.MenuService;

import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/menus")
public class MenuController {

    private final MenuService menuService;

    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MenuResponse createMenu(
            @Valid @RequestBody MenuRequest request
    ) {
        return menuService.createMenu(request);
    }

    @GetMapping("/{id}")
    public MenuResponse getMenuById(@PathVariable Long id) {
        return menuService.getMenuById(id);
    }

    @GetMapping
    public List<MenuResponse> getMenusByDate(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date
    ) {
        return menuService.getMenusByDate(date);
    }

    @PatchMapping("/{id}/order-acceptance")
    public MenuResponse updateOrderAcceptance(
            @PathVariable Long id,
            @RequestParam boolean acceptingOrders
    ) {
        return menuService.updateOrderAcceptance(
                id,
                acceptingOrders
        );
    }
}
