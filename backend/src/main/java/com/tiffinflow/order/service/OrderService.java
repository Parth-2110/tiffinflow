
package com.tiffinflow.order.service;

import com.tiffinflow.catalog.CatalogItem;
import com.tiffinflow.catalog.CatalogItemRepository;
import com.tiffinflow.customer.Customer;
import com.tiffinflow.menu.entity.Menu;
import com.tiffinflow.menu.entity.MenuItem;
import com.tiffinflow.menu.repository.MenuItemRepository;
import com.tiffinflow.menu.repository.MenuRepository;
import com.tiffinflow.order.dto.CreateOrderRequest;
import com.tiffinflow.order.dto.OrderLineRequest;
import com.tiffinflow.order.entity.Order;
import com.tiffinflow.order.entity.OrderInstruction;
import com.tiffinflow.order.entity.OrderItem;
import com.tiffinflow.order.repository.OrderRepository;
import com.tiffinflow.packageconfig.entity.PackageComponent;
import com.tiffinflow.packageconfig.entity.PackageComponentType;
import com.tiffinflow.packageconfig.repository.PackageAllowedExtraRepository;
import com.tiffinflow.packageconfig.repository.PackageComponentRepository;
import com.tiffinflow.packageconfig.service.PackagePriceCalculatorService;
import com.tiffinflow.packageconfig.dto.PackagePriceCalculationRequest;
import com.tiffinflow.packageconfig.dto.PackagePriceCalculationResponse;
import com.tiffinflow.settings.BusinessSettings;
import com.tiffinflow.settings.repository.BusinessSettingsRepository;
import jakarta.persistence.EntityManager;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.tiffinflow.menu.sabji.entity.DailySabji;
import com.tiffinflow.menu.sabji.repository.DailySabjiRepository;
import com.tiffinflow.order.entity.CancellationActorType;
import com.tiffinflow.order.entity.DeliveryStatus;
import com.tiffinflow.billing.service.BillingService;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class OrderService {

    private static final BigDecimal ZERO = BigDecimal.ZERO;

    private final OrderRepository orderRepository;
    private final MenuRepository menuRepository;
    private final MenuItemRepository menuItemRepository;
    private final CatalogItemRepository catalogItemRepository;
    private final PackageComponentRepository packageComponentRepository;
    private final PackageAllowedExtraRepository packageAllowedExtraRepository;
    private final PackagePriceCalculatorService priceCalculator;
    private final BusinessSettingsRepository businessSettingsRepository;
    private final EntityManager entityManager;
    private final DailySabjiRepository dailySabjiRepository;
    private final BillingService billingService;

    public OrderService(
            OrderRepository orderRepository,
            MenuRepository menuRepository,
            MenuItemRepository menuItemRepository,
            CatalogItemRepository catalogItemRepository,
            PackageComponentRepository packageComponentRepository,
            PackageAllowedExtraRepository packageAllowedExtraRepository,
            PackagePriceCalculatorService priceCalculator,
            BusinessSettingsRepository businessSettingsRepository,
            EntityManager entityManager,
            DailySabjiRepository dailySabjiRepository,
            BillingService billingService
    ) {
        this.orderRepository = orderRepository;
        this.menuRepository = menuRepository;
        this.menuItemRepository = menuItemRepository;
        this.catalogItemRepository = catalogItemRepository;
        this.packageComponentRepository = packageComponentRepository;
        this.packageAllowedExtraRepository = packageAllowedExtraRepository;
        this.priceCalculator = priceCalculator;
        this.businessSettingsRepository = businessSettingsRepository;
        this.entityManager = entityManager;
        this.dailySabjiRepository = dailySabjiRepository;
        this.billingService = billingService;
    }

    @Transactional
    public Order createOrder(Long customerId, CreateOrderRequest request) {

        validateRequest(request);

        Order existing = orderRepository
                .findByCustomerIdAndIdempotencyKey(
                        customerId,
                        request.idempotencyKey()
                )
                .orElse(null);

        if (existing != null) {
            return existing;
        }

        Customer customer = entityManager.find(Customer.class, customerId);

        if (customer == null || !customer.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Customer not found or inactive"
            );
        }

        Menu menu = menuRepository.findById(request.menuId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Menu not found"
                ));

        validateMenu(menu);

        Order order = new Order();
        order.setCustomer(customer);
        order.setMenu(menu);
        order.setFlatNumberSnapshot(customer.getFlatNumber());
        order.setIdempotencyKey(request.idempotencyKey());

        for (OrderLineRequest line : request.items()) {
            if (line == null || line.menuItemId() == null) {
                throw badRequest("Every order line must contain a menu item");
            }

            if (line.quantity() == null
                    || line.quantity().compareTo(ZERO) <= 0) {
                throw badRequest("Item quantity must be greater than zero");
            }

            MenuItem menuItem = menuItemRepository.findById(line.menuItemId())
                    .orElseThrow(() -> badRequest("Menu item not found"));

            if (!menuItem.getMenu().getId().equals(menu.getId())) {
                throw badRequest("Item does not belong to the selected menu");
            }

            if (!menuItem.isAvailable()) {
                throw badRequest("This item is currently unavailable");
            }

            CatalogItem catalogItem = menuItem.getCatalogItem();

            if (!catalogItem.isActive()) {
                throw badRequest("This catalogue item is inactive");
            }

            if (catalogItem.getItemKind() == CatalogItem.ItemKind.EXTRA) {
                throw badRequest("Extras cannot be ordered as standalone menu items");
            }

            boolean isConfiguredPackage =
                    packageComponentRepository
                            .existsByPackageCatalogItemId(catalogItem.getId());

            System.out.println("PACKAGE CHECK: ID=" + catalogItem.getId()
                    + ", CONFIGURED=" + isConfiguredPackage);

            if (isConfiguredPackage) {
                addPackageLine(order, menu, menuItem, line);
            } else {
                addIndividualLine(order, menuItem, line);
            }
        }

        if (request.instructions() != null) {
            for (String instructionText : request.instructions()) {
                if (instructionText == null
                        || instructionText.isBlank()
                        || instructionText.length() > 1000) {
                    throw badRequest("Instructions must contain 1 to 1000 characters");
                }

                OrderInstruction instruction = new OrderInstruction();
                instruction.setOrder(order);
                instruction.setInstructionText(instructionText.trim());
                order.getInstructions().add(instruction);
            }
        }

        return orderRepository.save(order);
    }

    private void addIndividualLine(
            Order order,
            MenuItem menuItem,
            OrderLineRequest line
    ) {
        if (line.chapatiQuantity() != null
                || line.selectedSabjiId() != null
                || (line.extras() != null && !line.extras().isEmpty())) {
            throw badRequest(
                    "Package customizations cannot be applied to individual items"
            );
        }

        CatalogItem item = menuItem.getCatalogItem();

        BigDecimal lineTotal = item.getUnitPrice()
                .multiply(line.quantity());

        OrderItem orderItem = new OrderItem();
        orderItem.setOrder(order);
        orderItem.setCatalogItem(item);
        orderItem.setItemNameSnapshot(item.getName());
        orderItem.setUnitPriceSnapshot(item.getUnitPrice());
        orderItem.setQuantity(line.quantity());
        orderItem.setLineTotal(lineTotal);
        orderItem.setIncludedInPackage(false);

        order.getItems().add(orderItem);
    }


    private void addPackageLine(
            Order order,
            Menu menu,
            MenuItem packageMenuItem,
            OrderLineRequest line
    ) {
        CatalogItem packageItem = packageMenuItem.getCatalogItem();

        if (line.quantity().stripTrailingZeros().scale() > 0) {
            throw badRequest("Package quantity must be a whole number");
        }

        List<PackageComponent> components =
                packageComponentRepository
                        .findAllByPackageCatalogItemIdOrderByIdAsc(
                                packageItem.getId()
                        );

        if (components.isEmpty()) {
            throw badRequest("Package configuration is missing");
        }

        // Validate optional Sabji selection.
        boolean hasSabjiSelection = components.stream()
                .anyMatch(c -> c.getComponentType()
                        == PackageComponentType.MENU_SELECTION);

        DailySabji selectedSabji = null;

        if (hasSabjiSelection) {

            if (line.selectedSabjiId() == null) {
                throw badRequest("Please select one Sabji for this package");
            }

            selectedSabji = dailySabjiRepository
                    .findByIdAndMenuId(
                            line.selectedSabjiId(),
                            menu.getId()
                    )
                    .orElseThrow(() ->
                            badRequest("Selected Sabji was not found in this menu")
                    );

            if (!selectedSabji.isAvailable()) {
                throw badRequest("Selected Sabji is currently unavailable");
            }

        } else if (line.selectedSabjiId() != null) {
            throw badRequest("This package does not support Sabji selection");
        }

        // Find the configured Chapati component, if one exists.
        PackageComponent chapatiComponent = components.stream()
                .filter(c -> c.getComponentType()
                        == PackageComponentType.FIXED_ITEM)
                .filter(this::isChapatiComponent)
                .findFirst()
                .orElse(null);

        Integer selectedChapatiQuantity = null;

        if (chapatiComponent != null) {

            try {
                int defaultQuantity =
                        chapatiComponent.getIncludedQuantity().intValueExact();

                selectedChapatiQuantity =
                        line.chapatiQuantity() == null
                                ? defaultQuantity
                                : line.chapatiQuantity();

            } catch (ArithmeticException ex) {
                throw badRequest(
                        "Configured Chapati quantity must be a whole number"
                );
            }

            if (selectedChapatiQuantity < 1) {
                throw badRequest("Minimum Chapati quantity must be 1");
            }

        } else if (line.chapatiQuantity() != null) {
            throw badRequest(
                    "This package does not contain Chapati and cannot be customized"
            );
        }

        // Calculate package price.
        PackagePriceCalculationRequest priceRequest =
                new PackagePriceCalculationRequest(
                        selectedChapatiQuantity,
                        line.extras() == null
                                ? List.of()
                                : line.extras().stream()
                                  .map(e ->
                                       new PackagePriceCalculationRequest
                                           .ExtraQuantityRequest(
                                               e.catalogItemId(),
                                               e.quantity()
                                       )
                                  )
                                  .toList()
                );

        PackagePriceCalculationResponse calculation =
                priceCalculator.calculate(packageItem.getId(), priceRequest);

        BigDecimal packageQuantity = line.quantity();

        BigDecimal packageUnitPrice = calculation.basePrice()
                .add(calculation.chapatiAdjustment());

        // Create the package parent order item.
        OrderItem parent = new OrderItem();
        parent.setOrder(order);
        parent.setCatalogItem(packageItem);
        parent.setItemNameSnapshot(packageItem.getName());
        parent.setUnitPriceSnapshot(packageUnitPrice);
        parent.setQuantity(packageQuantity);
        parent.setLineTotal(packageUnitPrice.multiply(packageQuantity));
        parent.setIncludedInPackage(false);

        order.getItems().add(parent);

        // Save selected Sabji as a package component.
        if (selectedSabji != null) {
            addIncludedSabji(
                    order,
                    parent,
                    selectedSabji.getSabjiName(),
                    packageQuantity
            );
        }

        // Create the configured fixed components.
        for (PackageComponent component : components) {

            if (component.getComponentType()
                    != PackageComponentType.FIXED_ITEM) {
                continue;
            }

            // Egg Bhurji is represented by the combo parent.
            // Avoid creating a duplicate Egg Bhurji child.
            if ("EGG_BHURJI_CHAPATI".equals(packageItem.getCode())
                    && component.getComponentCatalogItemId() == null
                    && "Egg Bhurji".equalsIgnoreCase(
                    component.getComponentName()
            )) {
                continue;
            }

            BigDecimal componentQuantity = component.getIncludedQuantity();

            if (componentQuantity == null
                    || componentQuantity.compareTo(ZERO) <= 0) {
                continue;
            }

            // Use the customer's selected quantity for Chapati.
            if (component == chapatiComponent) {
                componentQuantity = BigDecimal.valueOf(
                        selectedChapatiQuantity
                );
            }

            BigDecimal totalComponentQuantity =
                    componentQuantity.multiply(packageQuantity);

            if (component.getComponentCatalogItemId() == null) {

                // Internal package component such as Dal or Rice.
                OrderItem child = new OrderItem();
                child.setOrder(order);
                child.setParentOrderItem(parent);
                child.setCatalogItem(null);
                child.setItemNameSnapshot(component.getComponentName());
                child.setUnitPriceSnapshot(ZERO);
                child.setQuantity(totalComponentQuantity);
                child.setLineTotal(ZERO);
                child.setIncludedInPackage(true);

                order.getItems().add(child);

            } else {

                CatalogItem componentItem = catalogItemRepository
                        .findById(component.getComponentCatalogItemId())
                        .orElseThrow(() -> badRequest(
                                "A configured package component no longer exists"
                        ));

                addIncludedItem(
                        order,
                        parent,
                        componentItem,
                        component.getComponentName() == null
                                ? componentItem.getName()
                                : component.getComponentName(),
                        totalComponentQuantity
                );
            }
        }

        // Add separately ordered extras.
        addPackageExtras(order, line, packageItem.getId());
    }


    private boolean isChapatiComponent(PackageComponent component) {

        String componentName = component.getComponentName();

        if (componentName != null
                && componentName.toLowerCase().contains("chapati")) {
            return true;
        }

        if (component.getComponentCatalogItemId() == null) {
            return false;
        }

        return catalogItemRepository.findById(
                component.getComponentCatalogItemId()
        ).map(item ->
                item.getName().toLowerCase().contains("chapati")
        ).orElse(false);
    }


    private void addIncludedItem(
            Order order,
            OrderItem parent,
            CatalogItem item,
            String snapshotName,
            BigDecimal quantity
    ) {
        OrderItem child = new OrderItem();
        child.setOrder(order);
        child.setParentOrderItem(parent);
        child.setCatalogItem(item);
        child.setItemNameSnapshot(snapshotName);
        child.setUnitPriceSnapshot(ZERO);
        child.setQuantity(quantity);
        child.setLineTotal(ZERO);
        child.setIncludedInPackage(true);

        order.getItems().add(child);
    }

    private void addIncludedSabji(
            Order order,
            OrderItem parent,
            String sabjiName,
            BigDecimal quantity
    ) {
        OrderItem child = new OrderItem();
        child.setOrder(order);
        child.setParentOrderItem(parent);

        // Daily Sabji is not a permanent catalogue item.
        child.setCatalogItem(null);

        // Preserve the selected name even if the daily menu changes later.
        child.setItemNameSnapshot(sabjiName);

        child.setUnitPriceSnapshot(ZERO);
        child.setQuantity(quantity);
        child.setLineTotal(ZERO);
        child.setIncludedInPackage(true);

        order.getItems().add(child);
    }

    private void addPackageExtras(
            Order order,
            OrderLineRequest line,
            Long packageCatalogItemId
    ) {
        if (line.extras() == null || line.extras().isEmpty()) {
            return;
        }

        Set<Long> allowedIds = packageAllowedExtraRepository
                .findAllByPackageCatalogItemId(packageCatalogItemId)
                .stream()
                .map(extra -> extra.getExtraCatalogItemId())
                .collect(java.util.stream.Collectors.toSet());

        for (OrderLineRequest.ExtraItemRequest extra : line.extras()) {
            if (extra == null
                    || extra.catalogItemId() == null
                    || extra.quantity() == null
                    || extra.quantity() <= 0
                    || !allowedIds.contains(extra.catalogItemId())) {
                throw badRequest("Invalid or unavailable package extra");
            }

            CatalogItem extraItem = catalogItemRepository
                    .findById(extra.catalogItemId())
                    .orElseThrow(() -> badRequest("Extra item not found"));

            if (!extraItem.isActive()
                    || extraItem.getItemKind() != CatalogItem.ItemKind.EXTRA) {
                throw badRequest("Selected extra is not available");
            }

            BigDecimal quantity = BigDecimal.valueOf(extra.quantity())
                    .multiply(line.quantity());

            OrderItem extraOrderItem = new OrderItem();
            extraOrderItem.setOrder(order);
            extraOrderItem.setCatalogItem(extraItem);
            extraOrderItem.setItemNameSnapshot(extraItem.getName());
            extraOrderItem.setUnitPriceSnapshot(extraItem.getUnitPrice());
            extraOrderItem.setQuantity(quantity);
            extraOrderItem.setLineTotal(
                    extraItem.getUnitPrice().multiply(quantity)
            );
            extraOrderItem.setIncludedInPackage(false);

            order.getItems().add(extraOrderItem);
        }
    }


    @Transactional
    public Order cancelOrder(
            Long orderId,
            Long actorId,
            CancellationActorType actorType,
            String reason
    ) {
        if (actorId == null || actorId <= 0 || actorType == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid authenticated user"
            );
        }

        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));

        // Customers can cancel only their own orders.
        if (actorType == CancellationActorType.CUSTOMER
                && !order.getCustomer().getId().equals(actorId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Order not found"
            );
        }

        // Delivered and already cancelled orders cannot be cancelled.
        if (order.getDeliveryStatus() != DeliveryStatus.NOT_DELIVERED) {
            throw badRequest(
                    "This order cannot be cancelled because it is already delivered or cancelled"
            );
        }

        // Customers must cancel before the configured meal cutoff.
        // Admins can cancel after cutoff, but only before delivery.
        if (actorType == CancellationActorType.CUSTOMER) {

            BusinessSettings settings = businessSettingsRepository.findById(
                    (short) 1
            ).orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Business settings have not been configured"
            ));

            ZoneId zone = ZoneId.of(settings.getTimezone());

            LocalTime cutoff = switch (order.getMenu().getMealSlot()) {
                case BREAKFAST -> settings.getBreakfastCutoffTime();
                case LUNCH -> settings.getLunchCutoffTime();
                case DINNER -> settings.getDinnerCutoffTime();
            };

            if (cutoff == null) {
                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Cancellation cutoff time has not been configured"
                );
            }

            var cutoffDateTime = order.getMenu()
                    .getMenuDate()
                    .atTime(cutoff)
                    .atZone(zone);

            if (!java.time.ZonedDateTime.now(zone).isBefore(cutoffDateTime)) {
                throw badRequest(
                        "Order cancellation is not allowed after the meal cutoff time"
                );
            }
        }

        if (reason != null && reason.length() > 500) {
            throw badRequest("Cancellation reason cannot exceed 500 characters");
        }

        order.setDeliveryStatus(DeliveryStatus.CANCELLED);
        order.setCancelledAt(OffsetDateTime.now(ZoneOffset.UTC));
        order.setCancelledByType(actorType);
        order.setCancelledById(actorId);
        order.setCancellationReason(
                reason == null || reason.isBlank() ? null : reason.trim()
        );

        return orderRepository.save(order);
    }


    @Transactional
    public Order markOrderAsDelivered(Long orderId) {

        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));

        if (order.getDeliveryStatus() != DeliveryStatus.NOT_DELIVERED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only orders that have not been delivered or cancelled can be marked as delivered"
            );
        }

        order.setDeliveryStatus(DeliveryStatus.DELIVERED);

        billingService.addDeliveredOrderToBill(order);

        return orderRepository.save(order);
    }


    private void validateMenu(Menu menu) {
        if (!menu.isAcceptingOrders()) {
            throw badRequest("This menu is not accepting orders");
        }

        BusinessSettings settings = businessSettingsRepository.findById(
                (short) 1
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Business settings have not been configured"
        ));

        ZoneId zone = ZoneId.of(settings.getTimezone());
        LocalDate today = LocalDate.now(zone);

        if (menu.getMenuDate().isBefore(today)) {
            throw badRequest("Orders cannot be placed for a past menu");
        }

        if (menu.getMenuDate().isAfter(today)) {
            return;
        }

        LocalTime cutoff = switch (menu.getMealSlot()) {
            case BREAKFAST -> settings.getBreakfastCutoffTime();
            case LUNCH -> settings.getLunchCutoffTime();
            case DINNER -> settings.getDinnerCutoffTime();
        };

        if (cutoff == null || !java.time.LocalTime.now(zone).isBefore(cutoff)) {
            throw badRequest("The ordering cutoff time for this menu has passed");
        }
    }

    private void validateRequest(CreateOrderRequest request) {
        if (request == null
                || request.menuId() == null
                || request.idempotencyKey() == null
                || request.idempotencyKey().isBlank()
                || request.idempotencyKey().length() > 100
                || request.items() == null
                || request.items().isEmpty()) {
            throw badRequest("Invalid order request");
        }

        if (request.instructions() != null
                && request.instructions().size() > 20) {
            throw badRequest("Too many order instructions");
        }
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
