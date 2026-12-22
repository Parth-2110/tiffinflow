
package com.tiffinflow.menu.controller;

import com.tiffinflow.menu.dto.MenuItemRequest;
import com.tiffinflow.menu.dto.MenuItemResponse;
import com.tiffinflow.menu.service.MenuItemService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/menus/{menuId}/items")
public class MenuItemController {

    private final MenuItemService menuItemService;

    public MenuItemController(MenuItemService menuItemService) {
        this.menuItemService = menuItemService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MenuItemResponse addMenuItem(
            @PathVariable Long menuId,
            @Valid @RequestBody MenuItemRequest request
    ) {
        return menuItemService.addMenuItem(menuId, request);
    }

    @GetMapping
    public List<MenuItemResponse> getMenuItems(
            @PathVariable Long menuId
    ) {
        return menuItemService.getMenuItems(menuId);
    }

    @PatchMapping("/{menuItemId}/availability")
    public MenuItemResponse updateAvailability(
            @PathVariable Long menuId,
            @PathVariable Long menuItemId,
            @RequestParam boolean available
    ) {
        return menuItemService.updateAvailability(
                menuId,
                menuItemId,
                available
        );
    }
}
