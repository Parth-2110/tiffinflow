
package com.tiffinflow.order.repository;

import com.tiffinflow.order.entity.Order;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.tiffinflow.order.entity.DeliveryStatus;
import java.time.LocalDate;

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

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM Order o JOIN FETCH o.menu WHERE o.id = :orderId")
    Optional<Order> findByIdForUpdate(@Param("orderId") Long orderId);

    List<Order> findAllByDeliveryStatusAndMenuMenuDateBetween(
            DeliveryStatus deliveryStatus,
            LocalDate startDate,
            LocalDate endDate
    );

    List<Order> findAllByCustomerIdAndDeliveryStatusAndMenuMenuDateBetween(
            Long customerId,
            DeliveryStatus deliveryStatus,
            LocalDate startDate,
            LocalDate endDate
    );
}
