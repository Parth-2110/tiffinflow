
package com.tiffinflow.kitchen.service;

import com.tiffinflow.kitchen.dto.KitchenSummaryResponse;
import com.tiffinflow.kitchen.dto.PackingListResponse;
import com.tiffinflow.kitchen.repository.KitchenRepository;
import com.tiffinflow.menu.entity.Menu;
import com.tiffinflow.order.entity.DeliveryStatus;
import com.tiffinflow.order.entity.Order;
import com.tiffinflow.order.entity.OrderInstruction;
import com.tiffinflow.order.entity.OrderItem;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

@Service
public class KitchenService {

    private static final String EGG_BHURJI_COMBO_CODE =
            "EGG_BHURJI_CHAPATI";

    private final KitchenRepository kitchenRepository;

    public KitchenService(KitchenRepository kitchenRepository) {
        this.kitchenRepository = kitchenRepository;
    }

    @Transactional(readOnly = true)
    public KitchenSummaryResponse getDailySummary(
            LocalDate menuDate,
            Menu.MealSlot mealSlot
    ) {
        List<Order> orders =
                kitchenRepository.findAllByMenuMenuDateAndMenuMealSlotAndDeliveryStatusNot(
                        menuDate,
                        mealSlot,
                        DeliveryStatus.CANCELLED
                );

        Map<String, BigDecimal> foodQuantities = new TreeMap<>();

        for (Order order : orders) {
            for (OrderItem item : getKitchenItems(order.getItems())) {
                foodQuantities.merge(
                        getKitchenItemName(item),
                        item.getQuantity(),
                        BigDecimal::add
                );
            }
        }

        List<KitchenSummaryResponse.FoodItemSummary> foodItems =
                new ArrayList<>();

        foodQuantities.forEach((itemName, quantity) ->
                foodItems.add(
                        new KitchenSummaryResponse.FoodItemSummary(
                                itemName,
                                quantity
                        )
                )
        );

        return new KitchenSummaryResponse(
                menuDate,
                mealSlot.name(),
                orders.size(),
                foodItems
        );
    }

    @Transactional(readOnly = true)
    public PackingListResponse getPackingList(
            LocalDate menuDate,
            Menu.MealSlot mealSlot
    ) {
        List<Order> orders =
                kitchenRepository.findAllByMenuMenuDateAndMenuMealSlotAndDeliveryStatusNot(
                        menuDate,
                        mealSlot,
                        DeliveryStatus.CANCELLED
                );

        List<PackingListResponse.CustomerPacking> customers =
                new ArrayList<>();

        for (Order order : orders) {

            Map<String, BigDecimal> itemQuantities = new TreeMap<>();

            for (OrderItem item : getKitchenItems(order.getItems())) {
                itemQuantities.merge(
                        getKitchenItemName(item),
                        item.getQuantity(),
                        BigDecimal::add
                );
            }

            List<PackingListResponse.PackingItem> packingItems =
                    new ArrayList<>();

            itemQuantities.forEach((itemName, quantity) ->
                    packingItems.add(
                            new PackingListResponse.PackingItem(
                                    itemName,
                                    quantity
                            )
                    )
            );

            List<String> instructions = order.getInstructions()
                    .stream()
                    .map(OrderInstruction::getInstructionText)
                    .toList();

            customers.add(
                    new PackingListResponse.CustomerPacking(
                            order.getId(),
                            order.getCustomer().getFullName(),
                            order.getFlatNumberSnapshot(),
                            packingItems,
                            instructions
                    )
            );
        }

        customers.sort(
                Comparator.comparing(
                        PackingListResponse.CustomerPacking::flatNumber,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
                )
        );

        return new PackingListResponse(
                menuDate,
                mealSlot.name(),
                orders.size(),
                customers
        );
    }

    private List<OrderItem> getKitchenItems(List<OrderItem> items) {

        Set<Long> parentIds = new HashSet<>();

        for (OrderItem item : items) {
            if (item.getParentOrderItem() != null) {
                parentIds.add(item.getParentOrderItem().getId());
            }
        }

        List<OrderItem> kitchenItems = new ArrayList<>();

        for (OrderItem item : items) {

            boolean hasChildren =
                    item.getId() != null && parentIds.contains(item.getId());

            if (!hasChildren) {
                kitchenItems.add(item);
                continue;
            }

            // The Egg Bhurji combo parent represents actual food.
            if (isEggBhurjiCombo(item)) {
                kitchenItems.add(item);
            }

            // Other package parents are excluded.
        }

        return kitchenItems;
    }

    private boolean isEggBhurjiCombo(OrderItem item) {
        return item.getCatalogItem() != null
                && EGG_BHURJI_COMBO_CODE.equals(
                item.getCatalogItem().getCode()
        );
    }

    private String getKitchenItemName(OrderItem item) {
        if (isEggBhurjiCombo(item)) {
            return "Egg Bhurji";
        }

        return item.getItemNameSnapshot();
    }
}
