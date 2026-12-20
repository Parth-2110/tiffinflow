
package com.tiffinflow.catalog;

import org.springframework.stereotype.Component;

@Component
public class CatalogItemMapper {

    public CatalogItemResponse toResponse(CatalogItem catalogItem) {

        return new CatalogItemResponse(
                catalogItem.getId(),
                catalogItem.getCode(),
                catalogItem.getName(),
                catalogItem.getDescription(),
                catalogItem.getItemKind(),
                catalogItem.getItemCategory(),
                catalogItem.getUnitPrice(),
                catalogItem.isActive(),
                catalogItem.getCreatedAt(),
                catalogItem.getUpdatedAt()
        );
    }
}
