package com.tiffinflow.order.dto;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long orderItemId,
        Long parentOrderItemId,
        String itemName,
        BigDecimal unitPrice,
        BigDecimal quantity,
        BigDecimal lineTotal,
        boolean includedInPackage
) {
}