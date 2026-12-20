
package com.tiffinflow.catalog;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record CatalogItemResponse(

        Long id,
        String code,
        String name,
        String description,
        CatalogItem.ItemKind itemKind,
        CatalogItem.ItemCategory itemCategory,
        BigDecimal unitPrice,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt

) {}
