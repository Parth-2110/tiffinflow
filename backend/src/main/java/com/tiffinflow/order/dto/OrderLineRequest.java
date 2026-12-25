package com.tiffinflow.order.dto;

import java.math.BigDecimal;
import java.util.List;

public record OrderLineRequest(
        Long menuItemId,
        BigDecimal quantity,
        Integer chapatiQuantity,
        Long selectedSabjiId,
        List<ExtraItemRequest> extras
) {
    public record ExtraItemRequest(
            Long catalogItemId,
            Integer quantity
    ) {
    }
}