
package com.tiffinflow.menu.service;

import com.tiffinflow.menu.DuplicateMenuException;
import com.tiffinflow.menu.MenuNotFoundException;
import com.tiffinflow.menu.dto.MenuRequest;
import com.tiffinflow.menu.dto.MenuResponse;
import com.tiffinflow.menu.entity.Menu;
import com.tiffinflow.menu.mapper.MenuMapper;
import com.tiffinflow.menu.repository.MenuRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class MenuService {

    private final MenuRepository menuRepository;
    private final MenuMapper menuMapper;

    public MenuService(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
        this.menuMapper = new MenuMapper();
    }

    public MenuResponse createMenu(MenuRequest request) {

        if (menuRepository.existsByMenuDateAndMealSlot(
                request.menuDate(),
                request.mealSlot()
        )) {
            throw new DuplicateMenuException(
                    request.menuDate(),
                    request.mealSlot()
            );
        }

        Menu menu = new Menu();
        menu.setMenuDate(request.menuDate());
        menu.setMealSlot(request.mealSlot());

        Menu savedMenu = menuRepository.save(menu);

        return menuMapper.toMenuResponse(savedMenu);
    }

    @Transactional(readOnly = true)
    public MenuResponse getMenuById(Long id) {

        Menu menu = menuRepository.findById(id)
                .orElseThrow(() -> new MenuNotFoundException(id));

        return menuMapper.toMenuResponse(menu);
    }

    @Transactional(readOnly = true)
    public List<MenuResponse> getMenusByDate(LocalDate menuDate) {

        return menuRepository
                .findAllByMenuDateOrderByMealSlotAsc(menuDate)
                .stream()
                .map(menuMapper::toMenuResponse)
                .toList();
    }

    public MenuResponse updateOrderAcceptance(
            Long id,
            boolean acceptingOrders
    ) {

        Menu menu = menuRepository.findById(id)
                .orElseThrow(() -> new MenuNotFoundException(id));

        menu.setAcceptingOrders(acceptingOrders);

        Menu updatedMenu = menuRepository.save(menu);

        return menuMapper.toMenuResponse(updatedMenu);
    }
}
