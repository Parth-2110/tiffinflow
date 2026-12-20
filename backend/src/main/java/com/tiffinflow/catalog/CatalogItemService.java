
package com.tiffinflow.catalog;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CatalogItemService {

    private final CatalogItemRepository catalogItemRepository;
    private final CatalogItemMapper catalogItemMapper;

    public CatalogItemService(
            CatalogItemRepository catalogItemRepository,
            CatalogItemMapper catalogItemMapper) {
        this.catalogItemRepository = catalogItemRepository;
        this.catalogItemMapper = catalogItemMapper;
    }

    public List<CatalogItemResponse> getAllActiveItems() {
        return catalogItemRepository.findAllByActiveTrue()
                .stream()
                .map(catalogItemMapper::toResponse)
                .toList();
    }

    public CatalogItemResponse getItemById(Long id) {
        CatalogItem item = findItemById(id);
        return catalogItemMapper.toResponse(item);
    }

    @Transactional
    public CatalogItemResponse createItem(CatalogItemRequest request) {

        String normalizedCode = request.code().trim().toUpperCase();

        if (catalogItemRepository.existsByCode(normalizedCode)) {
            throw new DuplicateCatalogItemCodeException(normalizedCode);
        }

        CatalogItem item = new CatalogItem();
        updateItemFields(item, request);

        // Store the normalized code.
        item.setCode(normalizedCode);

        CatalogItem savedItem = catalogItemRepository.save(item);

        return catalogItemMapper.toResponse(savedItem);
    }
    @Transactional
    public CatalogItemResponse updateItem(Long id, CatalogItemRequest request) {
        CatalogItem item = findItemById(id);

        String normalizedCode = request.code().trim().toUpperCase();

        if (!item.getCode().equals(normalizedCode)
                && catalogItemRepository.existsByCode(normalizedCode)) {
            throw new DuplicateCatalogItemCodeException(normalizedCode);
        }

        updateItemFields(item, request);
        item.setCode(normalizedCode);

        CatalogItem updatedItem = catalogItemRepository.save(item);
        return catalogItemMapper.toResponse(updatedItem);
    }

    @Transactional
    public void deactivateItem(Long id) {
        CatalogItem item = findItemById(id);
        item.setActive(false);
        catalogItemRepository.save(item);
    }

    private CatalogItem findItemById(Long id) {
        return catalogItemRepository.findById(id)
                .orElseThrow(() -> new CatalogItemNotFoundException(id));
    }

    private void updateItemFields(
            CatalogItem item,
            CatalogItemRequest request) {

        item.setCode(request.code().trim().toUpperCase());
        item.setName(request.name().trim());
        item.setDescription(request.description());
        item.setItemKind(request.itemKind());
        item.setItemCategory(request.itemCategory());
        item.setUnitPrice(request.unitPrice());

        if (request.active() != null) {
            item.setActive(request.active());
        }
    }
}
