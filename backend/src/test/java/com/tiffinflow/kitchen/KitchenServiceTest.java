
package com.tiffinflow.kitchen;

import com.tiffinflow.kitchen.dto.KitchenSummaryResponse;
import com.tiffinflow.kitchen.dto.PackingListResponse;
import com.tiffinflow.kitchen.repository.KitchenRepository;
import com.tiffinflow.kitchen.service.KitchenService;
import com.tiffinflow.menu.entity.Menu;
import com.tiffinflow.order.entity.DeliveryStatus;
import com.tiffinflow.order.entity.Order;
import com.tiffinflow.order.entity.OrderInstruction;
import com.tiffinflow.order.entity.OrderItem;
import com.tiffinflow.catalog.CatalogItem;
import com.tiffinflow.customer.Customer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KitchenServiceTest {

    @Mock
    private KitchenRepository kitchenRepository;

    @InjectMocks
    private KitchenService kitchenService;

    private LocalDate menuDate;

    @BeforeEach
    void setUp() {
        menuDate = LocalDate.of(2027, 1, 15);
    }

    @Test
    void shouldAggregateFoodQuantitiesAcrossOrders() {

        Order firstOrder = mockOrder(
                1L,
                List.of(
                        mockItem(1L, "Chapati", "2", null, null),
                        mockItem(2L, "Dal", "1", null, null)
                )
        );

        Order secondOrder = mockOrder(
                2L,
                List.of(
                        mockItem(3L, "Chapati", "3", null, null),
                        mockItem(4L, "Dal", "2", null, null)
                )
        );

        when(kitchenRepository
                .findAllByMenuMenuDateAndMenuMealSlotAndDeliveryStatusNot(
                        menuDate,
                        Menu.MealSlot.LUNCH,
                        DeliveryStatus.CANCELLED
                ))
                .thenReturn(List.of(firstOrder, secondOrder));

        KitchenSummaryResponse response =
                kitchenService.getDailySummary(
                        menuDate,
                        Menu.MealSlot.LUNCH
                );

        assertEquals(2, response.totalOrders());
        assertEquals(2, response.foodItems().size());

        assertFoodQuantity(response, "Chapati", "5");
        assertFoodQuantity(response, "Dal", "3");
    }

    @Test
    void shouldExcludeCancelledOrdersFromKitchenSummary() {

        Order activeOrder = mockOrder(
                1L,
                List.of(mockItem(1L, "Chapati", "3", null, null))
        );

        // Repository query excludes CANCELLED orders.
        when(kitchenRepository
                .findAllByMenuMenuDateAndMenuMealSlotAndDeliveryStatusNot(
                        menuDate,
                        Menu.MealSlot.LUNCH,
                        DeliveryStatus.CANCELLED
                ))
                .thenReturn(List.of(activeOrder));

        KitchenSummaryResponse response =
                kitchenService.getDailySummary(
                        menuDate,
                        Menu.MealSlot.LUNCH
                );

        assertEquals(1, response.totalOrders());
        assertFoodQuantity(response, "Chapati", "3");

        verify(kitchenRepository).findAllByMenuMenuDateAndMenuMealSlotAndDeliveryStatusNot(
                menuDate,
                Menu.MealSlot.LUNCH,
                DeliveryStatus.CANCELLED
        );
    }

    @Test
    void shouldShowEggBhurjiAndChapatiSeparatelyForCombo() {

        CatalogItem comboCatalogItem = mock(CatalogItem.class);
        when(comboCatalogItem.getCode())
                .thenReturn("EGG_BHURJI_CHAPATI");

        OrderItem comboParent = mock(OrderItem.class);
        when(comboParent.getId()).thenReturn(10L);
        when(comboParent.getCatalogItem()).thenReturn(comboCatalogItem);
        when(comboParent.getQuantity()).thenReturn(BigDecimal.ONE);

        OrderItem chapatiChild = mock(OrderItem.class);
        when(chapatiChild.getId()).thenReturn(11L);
        when(chapatiChild.getParentOrderItem()).thenReturn(comboParent);
        when(chapatiChild.getItemNameSnapshot()).thenReturn("Chapati");
        when(chapatiChild.getQuantity()).thenReturn(
                BigDecimal.valueOf(2)
        );

        Order order = mockOrder(
                1L,
                List.of(comboParent, chapatiChild)
        );

        when(kitchenRepository
                .findAllByMenuMenuDateAndMenuMealSlotAndDeliveryStatusNot(
                        menuDate,
                        Menu.MealSlot.LUNCH,
                        DeliveryStatus.CANCELLED
                ))
                .thenReturn(List.of(order));

        KitchenSummaryResponse response =
                kitchenService.getDailySummary(
                        menuDate,
                        Menu.MealSlot.LUNCH
                );

        assertEquals(2, response.foodItems().size());
        assertFoodQuantity(response, "Egg Bhurji", "1");
        assertFoodQuantity(response, "Chapati", "2");
    }

    @Test
    void shouldIncludeStandaloneExtrasInKitchenSummary() {

        Order order = mockOrder(
                1L,
                List.of(
                        mockItem(1L, "Full Tiffin", "1", null, null),
                        mockItem(2L, "Pickle", "2", null, null)
                )
        );

        when(kitchenRepository
                .findAllByMenuMenuDateAndMenuMealSlotAndDeliveryStatusNot(
                        menuDate,
                        Menu.MealSlot.LUNCH,
                        DeliveryStatus.CANCELLED
                ))
                .thenReturn(List.of(order));

        KitchenSummaryResponse response =
                kitchenService.getDailySummary(
                        menuDate,
                        Menu.MealSlot.LUNCH
                );

        // Standalone items are included.
        // Package parents without combo children are included only
        // when they have no children; this test uses standalone roots.
        assertFoodQuantity(response, "Full Tiffin", "1");
        assertFoodQuantity(response, "Pickle", "2");
    }

    @Test
    void shouldCreateCustomerWisePackingList() {

        OrderItem chapati = mockItem(
                1L, "Chapati", "3", null, null
        );

        OrderItem pickle = mockItem(
                2L, "Pickle", "1", null, null
        );

        Order order = mockOrder(
                101L,
                List.of(chapati, pickle)
        );

        when(order.getId()).thenReturn(101L);

        Customer customer = mock(Customer.class);
        when(customer.getFullName()).thenReturn("Test Customer");
        when(order.getCustomer()).thenReturn(customer);
        when(order.getFlatNumberSnapshot()).thenReturn("A-101");

        OrderInstruction instruction = mock(OrderInstruction.class);
        when(instruction.getInstructionText())
                .thenReturn("Less spicy");

        when(order.getInstructions())
                .thenReturn(List.of(instruction));

        when(kitchenRepository
                .findAllByMenuMenuDateAndMenuMealSlotAndDeliveryStatusNot(
                        menuDate,
                        Menu.MealSlot.LUNCH,
                        DeliveryStatus.CANCELLED
                ))
                .thenReturn(List.of(order));

        PackingListResponse response =
                kitchenService.getPackingList(
                        menuDate,
                        Menu.MealSlot.LUNCH
                );

        assertEquals(1, response.totalOrders());
        assertEquals(1, response.customers().size());

        PackingListResponse.CustomerPacking customerPacking =
                response.customers().get(0);

        assertEquals(101L, customerPacking.orderId());
        assertEquals("Test Customer", customerPacking.customerName());
        assertEquals("A-101", customerPacking.flatNumber());
        assertEquals(List.of("Less spicy"), customerPacking.instructions());
        assertEquals(2, customerPacking.items().size());
    }

    @Test
    void shouldSortPackingListByFlatNumber() {

        Order orderB = mockPackingOrder(2L, "B-202", "Customer B");
        Order orderA = mockPackingOrder(1L, "A-101", "Customer A");

        when(kitchenRepository
                .findAllByMenuMenuDateAndMenuMealSlotAndDeliveryStatusNot(
                        menuDate,
                        Menu.MealSlot.LUNCH,
                        DeliveryStatus.CANCELLED
                ))
                .thenReturn(List.of(orderB, orderA));

        PackingListResponse response =
                kitchenService.getPackingList(
                        menuDate,
                        Menu.MealSlot.LUNCH
                );

        assertEquals("A-101",
                response.customers().get(0).flatNumber());

        assertEquals("B-202",
                response.customers().get(1).flatNumber());
    }

    // ---------------- Test helpers ----------------

    private Order mockOrder(Long orderId, List<OrderItem> items) {
        Order order = mock(Order.class);

        when(order.getItems()).thenReturn(items);

        return order;
    }

    private Order mockPackingOrder(
            Long orderId,
            String flatNumber,
            String customerName
    ) {
        Order order = mockOrder(
                orderId,
                List.of(mockItem(
                        orderId,
                        "Chapati",
                        "2",
                        null,
                        null
                ))
        );

        when(order.getId()).thenReturn(orderId);

        Customer customer = mock(Customer.class);
        when(customer.getFullName()).thenReturn(customerName);

        when(order.getCustomer()).thenReturn(customer);
        when(order.getFlatNumberSnapshot()).thenReturn(flatNumber);

        return order;
    }

    private OrderItem mockItem(
            Long itemId,
            String itemName,
            String quantity,
            OrderItem parent,
            CatalogItem catalogItem
    ) {
        OrderItem item = mock(OrderItem.class);

        when(item.getId()).thenReturn(itemId);
        when(item.getItemNameSnapshot()).thenReturn(itemName);
        when(item.getQuantity()).thenReturn(new BigDecimal(quantity));
        when(item.getParentOrderItem()).thenReturn(parent);
        when(item.getCatalogItem()).thenReturn(catalogItem);

        return item;
    }

    private void assertFoodQuantity(
            KitchenSummaryResponse response,
            String itemName,
            String expectedQuantity
    ) {
        KitchenSummaryResponse.FoodItemSummary item =
                response.foodItems()
                        .stream()
                        .filter(food -> food.itemName().equals(itemName))
                        .findFirst()
                        .orElseThrow(() ->
                                new AssertionError(
                                        "Food item not found: " + itemName
                                )
                        );

        assertEquals(
                0,
                new BigDecimal(expectedQuantity)
                        .compareTo(item.totalQuantity())
        );
    }
}
