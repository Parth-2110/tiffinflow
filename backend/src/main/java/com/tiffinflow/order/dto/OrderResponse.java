
package com.tiffinflow.order.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record OrderResponse(
        Long orderId,
        Long menuId,
        String mealSlot,
        String menuDate,
        String deliveryStatus,
        String flatNumber,
        BigDecimal totalAmount,
        OffsetDateTime createdAt,
        List<OrderItemResponse> items,
        List<String> instructions,
        OffsetDateTime cancelledAt,
        String cancelledByType,
        Long cancelledById,
        String cancellationReason
) {
}
