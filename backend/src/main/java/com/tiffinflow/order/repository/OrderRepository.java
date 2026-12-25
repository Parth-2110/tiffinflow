package com.tiffinflow.order.repository;

import com.tiffinflow.order.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByCustomerIdAndMenuId(Long customerId, Long menuId);

    Optional<Order> findByCustomerIdAndIdempotencyKey(
            Long customerId,
            String idempotencyKey
    );

    Optional<Order> findByIdAndCustomerId(Long id, Long customerId);

    List<Order> findAllByCustomerIdOrderByCreatedAtDesc(Long customerId);
}