
package com.tiffinflow.menu.sabji.dto;

import java.time.OffsetDateTime;

public record DailySabjiResponse(
        Long id,
        Long menuId,
        String sabjiName,
        boolean available,
        Integer displayOrder,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
