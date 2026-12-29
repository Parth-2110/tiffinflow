
package com.tiffinflow.order.integration;

import com.tiffinflow.order.dto.CreateOrderRequest;
import com.tiffinflow.order.dto.OrderLineRequest;
import com.tiffinflow.order.entity.Order;
import com.tiffinflow.order.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Testcontainers
@Transactional
@TestPropertySource(properties = {
        "spring.datasource.driver-class-name=org.postgresql.Driver",
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.flyway.enabled=true",
        "tiffinflow.security.access-token-expiration=900",
        "tiffinflow.security.refresh-token-expiration=2592000"
})
class OrderServiceIntegrationTest {

    @Container
    static final PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:18.7")
                    .withDatabaseName("tiffinflow_test")
                    .withUsername("test")
                    .withPassword("test");

    private static final AtomicInteger MOBILE_SEQUENCE =
            new AtomicInteger(1);

    private static final AtomicInteger MENU_DATE_SEQUENCE =
            new AtomicInteger(1);

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("tiffinflow.security.jwt-secret",
                () -> "MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE=");
    }

    @Autowired
    private OrderService orderService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Fixture fullTiffin;

    @BeforeEach
    void setUp() {
        createBusinessSettings();
        fullTiffin = createPackage(
                "TEST_FULL_TIFFIN",
                "Test Full Tiffin",
                "120.00",
                true,
                3,
                false
        );
    }

    @Test
    void shouldUseDefaultThreeChapatisWhenQuantityIsNotProvided() {

        Order order = placeOrder(fullTiffin, null, 1);

        assertEquals(3, getComponentQuantity(
                order.getId(), "Chapati"
        ));

        assertMoney("120.00", getPackageUnitPrice(order.getId()));
    }

    @Test
    void shouldApplyFifteenRupeeDiscountWhenOneChapatiIsRemoved() {

        Order order = placeOrder(fullTiffin, 2, 1);

        assertEquals(2, getComponentQuantity(
                order.getId(), "Chapati"
        ));

        assertMoney("105.00", getPackageUnitPrice(order.getId()));
    }

    @Test
    void shouldAddFifteenRupeesWhenOneChapatiIsAdded() {

        Order order = placeOrder(fullTiffin, 4, 1);

        assertEquals(4, getComponentQuantity(
                order.getId(), "Chapati"
        ));

        assertMoney("135.00", getPackageUnitPrice(order.getId()));
    }

    @Test
    void shouldSaveCorrectEggBhurjiComboComponents() {

        Fixture combo = createPackage(
                "EGG_BHURJI_CHAPATI",
                "Egg Bhurji + Chapati",
                "80.00",
                true,
                3,
                true
        );

        Order order = placeOrder(combo, 2, 1);

        // One Egg Bhurji combo parent must be saved.
        assertEquals(1, getEggBhurjiComboParentCount(order.getId()));

        // Two Chapatis must be saved as child components.
        assertEquals(2, getComponentQuantity(
                order.getId(), "Chapati"
        ));

        // One Chapati removed means ₹15 discount.
        assertMoney("65.00", getPackageUnitPrice(order.getId()));
    }

    private int getEggBhurjiComboParentCount(Long orderId) {

        return jdbcTemplate.queryForObject("""
            SELECT COUNT(*)
            FROM order_item oi
            JOIN catalog_item ci
                ON ci.id = oi.catalog_item_id
            WHERE oi.order_id = ?
              AND oi.parent_order_item_id IS NULL
              AND ci.code = 'EGG_BHURJI_CHAPATI'
            """,
                Integer.class,
                orderId
        );
    }

    @Test
    void shouldApplyThirtyRupeeDiscountForOneChapatiInHalfTiffin() {

        Fixture halfTiffin = createPackage(
                "TEST_HALF_TIFFIN",
                "Test Half Tiffin",
                "100.00",
                true,
                3,
                false
        );

        Order order = placeOrder(halfTiffin, 1, 1);

        assertEquals(1, getComponentQuantity(
                order.getId(), "Chapati"
        ));

        assertMoney("70.00", getPackageUnitPrice(order.getId()));
    }

    @Test
    void shouldAllowPackageWithoutChapati() {

        Fixture packageWithoutChapati = createPackage(
                "TEST_DAL_RICE",
                "Test Dal Rice",
                "90.00",
                false,
                0,
                false
        );

        Order order = placeOrder(
                packageWithoutChapati, null, 1
        );

        assertMoney("90.00", getPackageUnitPrice(order.getId()));

        assertEquals(1, getComponentQuantity(
                order.getId(), "Dal"
        ));
    }

    @Test
    void shouldRejectChapatiCustomizationForPackageWithoutChapati() {

        Fixture packageWithoutChapati = createPackage(
                "TEST_RICE_ONLY",
                "Test Rice Only",
                "50.00",
                false,
                0,
                false
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> placeOrder(packageWithoutChapati, 2, 1)
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );
    }

    @Test
    void shouldRejectZeroChapatis() {

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> placeOrder(fullTiffin, 0, 1)
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );
    }

    // --------------------------------------------------
    // Test data creation
    // --------------------------------------------------

    private void createBusinessSettings() {

        jdbcTemplate.update("""
                INSERT INTO business_settings (
                    singleton_id,
                    business_name,
                    contact_number,
                    currency_code,
                    timezone,
                    breakfast_cutoff_time,
                    lunch_cutoff_time,
                    dinner_cutoff_time,
                    created_at,
                    updated_at
                )
                VALUES (
                    1,
                    'Test Tiffin Business',
                    '9999999999',
                    'INR',
                    'Asia/Kolkata',
                    '08:00:00',
                    '11:00:00',
                    '19:00:00',
                    CURRENT_TIMESTAMP,
                    CURRENT_TIMESTAMP
                )
                ON CONFLICT (singleton_id)
                DO UPDATE SET
                    timezone = EXCLUDED.timezone
                """);
    }

    private Fixture createPackage(
            String code,
            String name,
            String basePrice,
            boolean containsChapati,
            int defaultChapatis,
            boolean eggBhurjiCombo
    ) {

        Long customerId = insertCustomer();

        Long packageId;

        if (eggBhurjiCombo) {
            packageId = jdbcTemplate.queryForObject(
                    "SELECT id FROM catalog_item WHERE code = ?",
                    Long.class,
                    "EGG_BHURJI_CHAPATI"
            );
        } else {
            packageId = insertCatalogItem(
                    code,
                    name,
                    "MAIN",
                    "PACKAGE",
                    basePrice
            );
        }

        Long menuId = jdbcTemplate.queryForObject(
                """
                INSERT INTO menu (
                    menu_date,
                    meal_slot,
                    is_accepting_orders,
                    created_at,
                    updated_at
                )
                VALUES (
                    ?,
                    'LUNCH',
                    TRUE,
                    CURRENT_TIMESTAMP,
                    CURRENT_TIMESTAMP
                )
                RETURNING id
                """,
                Long.class,
                LocalDate.now().plusDays(
                        10 + MENU_DATE_SEQUENCE.getAndIncrement()
                )
        );

        Long menuItemId = jdbcTemplate.queryForObject("""
                INSERT INTO menu_item (
                    menu_id,
                    catalog_item_id,
                    is_available,
                    display_order,
                    created_at,
                    updated_at
                )
                VALUES (?, ?, TRUE, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                RETURNING id
                """, Long.class, menuId, packageId);

        if (containsChapati && !eggBhurjiCombo) {

            Long chapatiId = insertCatalogItem(
                    code + "_CHAPATI",
                    "Chapati",
                    "MAIN",
                    "ROTI",
                    "15.00"
            );

            insertPackageComponent(
                    packageId,
                    chapatiId,
                    null,
                    BigDecimal.valueOf(defaultChapatis),
                    BigDecimal.valueOf(defaultChapatis),
                    new BigDecimal("15.00"),
                    new BigDecimal("15.00")
            );

        } else if (!containsChapati) {

            Long dalId = insertCatalogItem(
                    code + "_DAL",
                    "Dal",
                    "MAIN",
                    "DAL",
                    "30.00"
            );

            insertPackageComponent(
                    packageId,
                    dalId,
                    null,
                    BigDecimal.ONE,
                    BigDecimal.ONE,
                    null,
                    null
            );
        }

        return new Fixture(customerId, menuId, menuItemId);
    }

    private Long insertCustomer() {

        String mobile = String.format(
                "900000%04d",
                MOBILE_SEQUENCE.getAndIncrement()
        );

        return jdbcTemplate.queryForObject("""
                INSERT INTO customer (
                    full_name,
                    mobile_number,
                    pin_hash,
                    flat_number,
                    is_active,
                    consent_accepted_at,
                    consent_notice_version,
                    created_at,
                    updated_at
                )
                VALUES (
                    'JUnit Test Customer',
                    ?,
                    'test-hash',
                    'TEST-101',
                    TRUE,
                    CURRENT_TIMESTAMP,
                    'TEST',
                    CURRENT_TIMESTAMP,
                    CURRENT_TIMESTAMP
                )
                RETURNING id
                """, Long.class, mobile);
    }

    private Long insertCatalogItem(
            String code,
            String name,
            String kind,
            String category,
            String price
    ) {

        return jdbcTemplate.queryForObject("""
                INSERT INTO catalog_item (
                    code,
                    name,
                    item_kind,
                    item_category,
                    unit_price,
                    is_active,
                    created_at,
                    updated_at
                )
                VALUES (
                    ?, ?, ?, ?, ?, TRUE,
                    CURRENT_TIMESTAMP,
                    CURRENT_TIMESTAMP
                )
                RETURNING id
                """,
                Long.class,
                code,
                name,
                kind,
                category,
                new BigDecimal(price)
        );
    }

    private void insertPackageComponent(
            Long packageId,
            Long componentId,
            String componentName,
            BigDecimal quantity,
            BigDecimal includedQuantity,
            BigDecimal reductionPrice,
            BigDecimal additionPrice
    ) {

        jdbcTemplate.update("""
                INSERT INTO package_component (
                    package_catalog_item_id,
                    component_type,
                    component_catalog_item_id,
                    component_name,
                    quantity,
                    included_quantity,
                    reduction_unit_price,
                    addition_unit_price,
                    created_at,
                    updated_at
                )
                VALUES (
                    ?,
                    'FIXED_ITEM',
                    ?,
                    ?,
                    ?,
                    ?,
                    ?,
                    ?,
                    CURRENT_TIMESTAMP,
                    CURRENT_TIMESTAMP
                )
                """,
                packageId,
                componentId,
                componentName,
                quantity,
                includedQuantity,
                reductionPrice,
                additionPrice
        );
    }

    // --------------------------------------------------
    // Order creation and database assertions
    // --------------------------------------------------

    private Order placeOrder(
            Fixture fixture,
            Integer chapatiQuantity,
            int packageQuantity
    ) {

        OrderLineRequest line = new OrderLineRequest(
                fixture.menuItemId(),
                BigDecimal.valueOf(packageQuantity),
                chapatiQuantity,
                null,
                List.of()
        );

        CreateOrderRequest request = new CreateOrderRequest(
                fixture.menuId(),
                "TEST-" + System.nanoTime(),
                List.of(line),
                null
        );

        return orderService.createOrder(
                fixture.customerId(),
                request
        );
    }

    private int getComponentQuantity(Long orderId, String itemName) {

        Integer quantity = jdbcTemplate.queryForObject("""
                SELECT COALESCE(SUM(quantity), 0)::INTEGER
                FROM order_item
                WHERE order_id = ?
                  AND item_name_snapshot = ?
                  AND parent_order_item_id IS NOT NULL
                """,
                Integer.class,
                orderId,
                itemName
        );

        return quantity == null ? 0 : quantity;
    }

    private BigDecimal getPackageUnitPrice(Long orderId) {

        return jdbcTemplate.queryForObject("""
                SELECT unit_price_snapshot
                FROM order_item
                WHERE order_id = ?
                  AND parent_order_item_id IS NULL
                """,
                BigDecimal.class,
                orderId
        );
    }

    private int getItemCount(Long orderId, String itemName) {

        return jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM order_item
                WHERE order_id = ?
                  AND item_name_snapshot = ?
                """,
                Integer.class,
                orderId,
                itemName
        );
    }

    private void assertMoney(String expected, BigDecimal actual) {
        assertEquals(
                0,
                new BigDecimal(expected).compareTo(actual),
                "Unexpected monetary amount"
        );
    }

    private record Fixture(
            Long customerId,
            Long menuId,
            Long menuItemId
    ) {
    }
}
