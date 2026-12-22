
package com.tiffinflow.menu.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record MenuItemResponse(

        Long id,
        Long catalogItemId,
        String catalogItemName,
        String itemCode,
        BigDecimal unitPrice,
        boolean available,
        int displayOrder,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt

) {
}
