
package com.tiffinflow.menu.service;

import com.tiffinflow.catalog.CatalogItem;
import com.tiffinflow.catalog.CatalogItemRepository;
import com.tiffinflow.menu.DuplicateMenuItemException;
import com.tiffinflow.menu.MenuItemNotFoundException;
import com.tiffinflow.menu.MenuNotFoundException;
import com.tiffinflow.menu.dto.MenuItemRequest;
import com.tiffinflow.menu.dto.MenuItemResponse;
import com.tiffinflow.menu.entity.Menu;
import com.tiffinflow.menu.entity.MenuItem;
import com.tiffinflow.menu.mapper.MenuMapper;
import com.tiffinflow.menu.repository.MenuItemRepository;
import com.tiffinflow.menu.repository.MenuRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MenuItemService {

    private final MenuRepository menuRepository;
    private final MenuItemRepository menuItemRepository;
    private final CatalogItemRepository catalogItemRepository;
    private final MenuMapper menuMapper;

    public MenuItemService(
            MenuRepository menuRepository,
            MenuItemRepository menuItemRepository,
            CatalogItemRepository catalogItemRepository
    ) {
        this.menuRepository = menuRepository;
        this.menuItemRepository = menuItemRepository;
        this.catalogItemRepository = catalogItemRepository;
        this.menuMapper = new MenuMapper();
    }

    public MenuItemResponse addMenuItem(
            Long menuId,
            MenuItemRequest request
    ) {

        Menu menu = menuRepository.findById(menuId)
                .orElseThrow(() -> new MenuNotFoundException(menuId));

        CatalogItem catalogItem = catalogItemRepository
                .findById(request.catalogItemId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Catalogue item not found with ID: "
                                + request.catalogItemId()
                ));

        if (!catalogItem.isActive()) {
            throw new IllegalArgumentException(
                    "Inactive catalogue items cannot be added to a menu"
            );
        }

        if (menuItemRepository.existsByMenuIdAndCatalogItemId(
                menuId,
                request.catalogItemId()
        )) {
            throw new DuplicateMenuItemException(
                    menuId,
                    request.catalogItemId()
            );
        }

        MenuItem menuItem = new MenuItem();
        menuItem.setMenu(menu);
        menuItem.setCatalogItem(catalogItem);
        menuItem.setDisplayOrder(request.displayOrder());

        MenuItem savedMenuItem = menuItemRepository.save(menuItem);

        return menuMapper.toMenuItemResponse(savedMenuItem);
    }

    @Transactional(readOnly = true)
    public List<MenuItemResponse> getMenuItems(Long menuId) {

        if (!menuRepository.existsById(menuId)) {
            throw new MenuNotFoundException(menuId);
        }

        return menuItemRepository
                .findAllByMenuIdOrderByDisplayOrderAsc(menuId)
                .stream()
                .map(menuMapper::toMenuItemResponse)
                .toList();
    }


    public MenuItemResponse updateAvailability(
            Long menuId,
            Long menuItemId,
            boolean available
    ) {
        MenuItem menuItem = menuItemRepository.findById(menuItemId)
                .orElseThrow(
                        () -> new MenuItemNotFoundException(menuItemId)
                );

        // Confirm that this item belongs to the requested menu.
        if (!menuItem.getMenu().getId().equals(menuId)) {
            throw new MenuItemNotFoundException(menuItemId);
        }

        menuItem.setAvailable(available);

        MenuItem updatedMenuItem = menuItemRepository.save(menuItem);

        return menuMapper.toMenuItemResponse(updatedMenuItem);
    }

}
