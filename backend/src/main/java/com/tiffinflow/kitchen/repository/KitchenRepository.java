
package com.tiffinflow.kitchen.repository;

import com.tiffinflow.menu.entity.Menu;
import com.tiffinflow.order.entity.DeliveryStatus;
import com.tiffinflow.order.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface KitchenRepository extends JpaRepository<Order, Long> {

    List<Order> findAllByMenuMenuDateAndMenuMealSlotAndDeliveryStatusNot(
            LocalDate menuDate,
            Menu.MealSlot mealSlot,
            DeliveryStatus excludedStatus
    );
}
