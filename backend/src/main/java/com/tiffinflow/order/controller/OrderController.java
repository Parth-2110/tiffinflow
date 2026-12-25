
package com.tiffinflow.order.controller;

import com.tiffinflow.order.dto.CreateOrderRequest;
import com.tiffinflow.order.dto.OrderItemResponse;
import com.tiffinflow.order.dto.OrderResponse;
import com.tiffinflow.order.entity.Order;
import com.tiffinflow.order.entity.OrderItem;
import com.tiffinflow.order.repository.OrderRepository;
import com.tiffinflow.order.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;
    private final OrderRepository orderRepository;

    public OrderController(
            OrderService orderService,
            OrderRepository orderRepository
    ) {
        this.orderService = orderService;
        this.orderRepository = orderRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody CreateOrderRequest request
    ) {
        Long customerId = getCustomerId(jwt);

        Order order = orderService.createOrder(customerId, request);

        return toResponse(order);
    }

    @GetMapping("/{orderId}")
    @Transactional(readOnly = true)
    public OrderResponse getOrder(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long orderId
    ) {
        Long customerId = getCustomerId(jwt);

        Order order = orderRepository
                .findByIdAndCustomerId(orderId, customerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));

        return toResponse(order);
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<OrderResponse> getCustomerOrders(
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long customerId = getCustomerId(jwt);

        return orderRepository
                .findAllByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private Long getCustomerId(Jwt jwt) {
        if (jwt == null || jwt.getSubject() == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        try {
            return Long.valueOf(jwt.getSubject());
        } catch (NumberFormatException exception) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid authenticated user"
            );
        }
    }

    private OrderResponse toResponse(Order order) {

        List<OrderItemResponse> itemResponses = order.getItems()
                .stream()
                .map(this::toItemResponse)
                .toList();

        BigDecimal totalAmount = order.getItems()
                .stream()
                .filter(item -> item.getParentOrderItem() == null)
                .map(OrderItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<String> instructions = order.getInstructions()
                .stream()
                .map(instruction -> instruction.getInstructionText())
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getMenu().getId(),
                order.getMenu().getMealSlot().name(),
                order.getMenu().getMenuDate().toString(),
                order.getDeliveryStatus().name(),
                order.getFlatNumberSnapshot(),
                totalAmount,
                order.getCreatedAt(),
                itemResponses,
                instructions
        );
    }

    private OrderItemResponse toItemResponse(OrderItem item) {
        return new OrderItemResponse(
                item.getId(),
                item.getParentOrderItem() == null
                        ? null
                        : item.getParentOrderItem().getId(),
                item.getItemNameSnapshot(),
                item.getUnitPriceSnapshot(),
                item.getQuantity(),
                item.getLineTotal(),
                item.isIncludedInPackage()
        );
    }
}
