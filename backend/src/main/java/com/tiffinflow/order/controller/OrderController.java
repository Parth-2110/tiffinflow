
package com.tiffinflow.order.controller;

import com.tiffinflow.order.dto.CancelOrderRequest;
import com.tiffinflow.order.dto.CreateOrderRequest;
import com.tiffinflow.order.dto.OrderItemResponse;
import com.tiffinflow.order.dto.OrderResponse;
import com.tiffinflow.order.entity.CancellationActorType;
import com.tiffinflow.order.entity.Order;
import com.tiffinflow.order.entity.OrderItem;
import com.tiffinflow.order.repository.OrderRepository;
import com.tiffinflow.order.service.OrderService;

import jakarta.validation.Valid;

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

    // Create a new order (customer only).
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody CreateOrderRequest request
    ) {
        Long customerId = getAuthenticatedUserId(jwt);

        Order order = orderService.createOrder(customerId, request);

        return toResponse(order);
    }

    // Cancel an order (customer or admin).
    @Transactional
    @PatchMapping("/{orderId}/cancel")
    public OrderResponse cancelOrder(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long orderId,
            @Valid @RequestBody(required = false) CancelOrderRequest request
    ) {
        Long actorId = getAuthenticatedUserId(jwt);

        String role = jwt.getClaimAsString("role");

        CancellationActorType actorType;

        try {
            actorType = CancellationActorType.valueOf(role);
        } catch (RuntimeException exception) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Invalid user role"
            );
        }

        String reason = request == null ? null : request.reason();

        Order order = orderService.cancelOrder(
                orderId,
                actorId,
                actorType,
                reason
        );

        return toResponse(order);
    }

    // Mark an order as delivered (admin only).
    @Transactional
    @PatchMapping("/{orderId}/deliver")
    public OrderResponse markOrderAsDelivered(
            @PathVariable Long orderId
    ) {
        Order order = orderService.markOrderAsDelivered(orderId);
        return toResponse(order);
    }

    // Retrieve one order belonging to the authenticated customer.
    @GetMapping("/{orderId}")
    @Transactional(readOnly = true)
    public OrderResponse getOrder(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long orderId
    ) {
        Long customerId = getAuthenticatedUserId(jwt);

        Order order = orderRepository
                .findByIdAndCustomerId(orderId, customerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));

        return toResponse(order);
    }

    // Retrieve order history for the authenticated customer.
    @GetMapping
    @Transactional(readOnly = true)
    public List<OrderResponse> getCustomerOrders(
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long customerId = getAuthenticatedUserId(jwt);

        return orderRepository
                .findAllByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Extract the authenticated user's database ID from JWT.
    private Long getAuthenticatedUserId(Jwt jwt) {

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

    // Convert Order entity into API response.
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
                instructions,
                order.getCancelledAt(),
                order.getCancelledByType() == null
                        ? null
                        : order.getCancelledByType().name(),
                order.getCancelledById(),
                order.getCancellationReason()
        );
    }

    // Convert individual order item into API response.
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
