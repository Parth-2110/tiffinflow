
package com.tiffinflow.catalog;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/catalog/items")
public class CatalogItemController {

    private final CatalogItemService catalogItemService;

    public CatalogItemController(CatalogItemService catalogItemService) {
        this.catalogItemService = catalogItemService;
    }

    @GetMapping
    public ResponseEntity<List<CatalogItemResponse>> getAllActiveItems() {
        return ResponseEntity.ok(catalogItemService.getAllActiveItems());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CatalogItemResponse> getItemById(
            @PathVariable Long id) {
        return ResponseEntity.ok(catalogItemService.getItemById(id));
    }

    @PostMapping
    public ResponseEntity<CatalogItemResponse> createItem(
            @Valid @RequestBody CatalogItemRequest request) {
        CatalogItemResponse response = catalogItemService.createItem(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CatalogItemResponse> updateItem(
            @PathVariable Long id,
            @Valid @RequestBody CatalogItemRequest request) {
        return ResponseEntity.ok(catalogItemService.updateItem(id, request));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivateItem(@PathVariable Long id) {
        catalogItemService.deactivateItem(id);
        return ResponseEntity.noContent().build();
    }
}
