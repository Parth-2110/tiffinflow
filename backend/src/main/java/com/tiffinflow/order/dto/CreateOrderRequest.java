package com.tiffinflow.order.dto;

import java.util.List;

public record CreateOrderRequest(
        Long menuId,
        String idempotencyKey,
        List<OrderLineRequest> items,
        List<String> instructions
) {
}