
package com.tiffinflow.menu.sabji.controller;

import com.tiffinflow.menu.sabji.dto.CreateDailySabjiRequest;
import com.tiffinflow.menu.sabji.dto.DailySabjiResponse;
import com.tiffinflow.menu.sabji.dto.UpdateDailySabjiRequest;
import com.tiffinflow.menu.sabji.service.DailySabjiService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/menus/{menuId}/sabjis")
public class DailySabjiController {

    private final DailySabjiService dailySabjiService;

    public DailySabjiController(DailySabjiService dailySabjiService) {
        this.dailySabjiService = dailySabjiService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DailySabjiResponse addSabji(
            @PathVariable Long menuId,
            @RequestBody CreateDailySabjiRequest request
    ) {
        return dailySabjiService.addSabji(menuId, request);
    }

    @GetMapping
    public List<DailySabjiResponse> getSabjis(
            @PathVariable Long menuId
    ) {
        return dailySabjiService.getSabjis(menuId);
    }

    @PatchMapping("/{sabjiId}")
    public DailySabjiResponse updateSabji(
            @PathVariable Long menuId,
            @PathVariable Long sabjiId,
            @RequestBody UpdateDailySabjiRequest request
    ) {
        return dailySabjiService.updateSabji(
                menuId, sabjiId, request
        );
    }
}
