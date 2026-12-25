
package com.tiffinflow.menu.sabji.service;

import com.tiffinflow.menu.entity.Menu;
import com.tiffinflow.menu.repository.MenuRepository;
import com.tiffinflow.menu.sabji.dto.CreateDailySabjiRequest;
import com.tiffinflow.menu.sabji.dto.DailySabjiResponse;
import com.tiffinflow.menu.sabji.dto.UpdateDailySabjiRequest;
import com.tiffinflow.menu.sabji.entity.DailySabji;
import com.tiffinflow.menu.sabji.repository.DailySabjiRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class DailySabjiService {

    private final DailySabjiRepository dailySabjiRepository;
    private final MenuRepository menuRepository;

    public DailySabjiService(
            DailySabjiRepository dailySabjiRepository,
            MenuRepository menuRepository
    ) {
        this.dailySabjiRepository = dailySabjiRepository;
        this.menuRepository = menuRepository;
    }

    @Transactional
    public DailySabjiResponse addSabji(
            Long menuId,
            CreateDailySabjiRequest request
    ) {
        if (request == null || request.sabjiName() == null
                || request.sabjiName().isBlank()) {
            throw badRequest("Sabji name is required");
        }

        String name = request.sabjiName().trim();

        if (name.length() > 150) {
            throw badRequest("Sabji name cannot exceed 150 characters");
        }

        int displayOrder = request.displayOrder() == null
                ? 0 : request.displayOrder();

        if (displayOrder < 0) {
            throw badRequest("Display order cannot be negative");
        }

        Menu menu = menuRepository.findById(menuId)
                .orElseThrow(() -> notFound("Menu not found"));

        if (dailySabjiRepository
                .existsByMenuIdAndSabjiNameIgnoreCase(menuId, name)) {
            throw badRequest("This Sabji is already added to this menu");
        }

        DailySabji sabji = new DailySabji();
        sabji.setMenu(menu);
        sabji.setSabjiName(name);
        sabji.setAvailable(true);
        sabji.setDisplayOrder(displayOrder);

        return toResponse(dailySabjiRepository.save(sabji));
    }

    @Transactional(readOnly = true)
    public List<DailySabjiResponse> getSabjis(Long menuId) {
        if (!menuRepository.existsById(menuId)) {
            throw notFound("Menu not found");
        }

        return dailySabjiRepository
                .findAllByMenuIdOrderByDisplayOrderAscIdAsc(menuId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public DailySabjiResponse updateSabji(
            Long menuId,
            Long sabjiId,
            UpdateDailySabjiRequest request
    ) {
        if (request == null
                || (request.available() == null
                && request.displayOrder() == null)) {
            throw badRequest(
                    "Provide availability or display order to update"
            );
        }

        DailySabji sabji = dailySabjiRepository
                .findByIdAndMenuId(sabjiId, menuId)
                .orElseThrow(() -> notFound(
                        "Sabji not found for this menu"
                ));

        if (request.available() != null) {
            sabji.setAvailable(request.available());
        }

        if (request.displayOrder() != null) {
            if (request.displayOrder() < 0) {
                throw badRequest("Display order cannot be negative");
            }
            sabji.setDisplayOrder(request.displayOrder());
        }

        return toResponse(dailySabjiRepository.save(sabji));
    }

    private DailySabjiResponse toResponse(DailySabji sabji) {
        return new DailySabjiResponse(
                sabji.getId(),
                sabji.getMenu().getId(),
                sabji.getSabjiName(),
                sabji.isAvailable(),
                sabji.getDisplayOrder(),
                sabji.getCreatedAt(),
                sabji.getUpdatedAt()
        );
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST, message
        );
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(
                HttpStatus.NOT_FOUND, message
        );
    }
}
