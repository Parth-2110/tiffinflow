
package com.tiffinflow.menu.mapper;

import com.tiffinflow.menu.dto.MenuItemResponse;
import com.tiffinflow.menu.dto.MenuResponse;
import com.tiffinflow.menu.entity.Menu;
import com.tiffinflow.menu.entity.MenuItem;

public class MenuMapper {

    public MenuResponse toMenuResponse(Menu menu) {

        return new MenuResponse(
                menu.getId(),
                menu.getMenuDate(),
                menu.getMealSlot(),
                menu.isAcceptingOrders(),
                menu.getCreatedAt(),
                menu.getUpdatedAt()
        );
    }

    public MenuItemResponse toMenuItemResponse(MenuItem menuItem) {

        return new MenuItemResponse(
                menuItem.getId(),
                menuItem.getCatalogItem().getId(),
                menuItem.getCatalogItem().getName(),
                menuItem.getCatalogItem().getCode(),
                menuItem.getCatalogItem().getUnitPrice(),
                menuItem.isAvailable(),
                menuItem.getDisplayOrder(),
                menuItem.getCreatedAt(),
                menuItem.getUpdatedAt()
        );
    }
}
