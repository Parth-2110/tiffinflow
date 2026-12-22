
package com.tiffinflow.menu.repository;

import com.tiffinflow.menu.entity.Menu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MenuRepository extends JpaRepository<Menu, Long> {

    Optional<Menu> findByMenuDateAndMealSlot(
            LocalDate menuDate,
            Menu.MealSlot mealSlot
    );

    List<Menu> findAllByMenuDateOrderByMealSlotAsc(LocalDate menuDate);

    boolean existsByMenuDateAndMealSlot(
            LocalDate menuDate,
            Menu.MealSlot mealSlot
    );
}