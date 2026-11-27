package com.freshmart.service;

import com.freshmart.exception.DuplicateEntityException;
import com.freshmart.exception.EntityNotFoundException;
import com.freshmart.exception.InvalidStateTransitionException;
import com.freshmart.exception.OrderValidationException;
import com.freshmart.exception.ValidationException;
import com.freshmart.model.Category;
import com.freshmart.model.Customer;
import com.freshmart.model.Order;
import com.freshmart.model.OrderStatus;
import com.freshmart.model.Product;
import com.freshmart.model.StockStatus;
import com.freshmart.model.TimeSlot;
import com.freshmart.observer.CustomerNotifier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks the services together: stock changes, NIC rules, search, invoice. */
class ServiceTest {

    private static final LocalDate TOMORROW = LocalDate.now().plusDays(1);

    private final List<String> notifications = new ArrayList<>();
    private ProductService productService;
    private CustomerService customerService;
    private OrderService orderService;
    private Customer customer;
    private Product carrot;

    @BeforeEach
    void setUp() {
        productService = new ProductService();
        customerService = new CustomerService();
        orderService = new OrderService(new CustomerNotifier(notifications::add));
        carrot = productService.addProduct("Carrot 1kg", Category.VEGETABLES, new BigDecimal("500"), 20);   // VEG001
        productService.addProduct("Fresh Milk 1L", Category.DAIRY, new BigDecimal("520"), 10);              // DAI001
        customer = customerService.register("200012345678", "Service Tester", "0771234567", "4 Park Road", "svc@example.com");
    }

    // ---- Orders and stock ----

    @Test
    void placingOrderReducesStockAndNotifies() {
        Order order = orderService.placeOrder(customer, Map.of(carrot, 5), TOMORROW, TimeSlot.MORNING);
        assertEquals(15, carrot.getStockQuantity());
        assertEquals(1001, order.getOrderId());
        assertEquals(List.of("[NOTIFICATION] To: svc@example.com. Order #1001 is now PLACED."), notifications);
    }

    @Test
    void cancellingOrderRestoresStock() {
        Order order = orderService.placeOrder(customer, Map.of(carrot, 5), TOMORROW, TimeSlot.MORNING);
        orderService.cancelOrder(customer, order.getOrderId());
        assertEquals(20, carrot.getStockQuantity());
        assertTrue(notifications.get(1).endsWith("is now CANCELLED."));
    }

    @Test
    void cancellingOutForDeliveryOrderKeepsStockReduced() {
        Order order = orderService.placeOrder(customer, Map.of(carrot, 5), TOMORROW, TimeSlot.MORNING);
        orderService.advanceOrderStatus(order.getOrderId());
        assertThrows(InvalidStateTransitionException.class, () -> orderService.cancelOrder(customer, order.getOrderId()));
        assertEquals(15, carrot.getStockQuantity());
    }

    @Test
    void adminMovesOrderOneStepAtATime() {
        Order order = orderService.placeOrder(customer, Map.of(carrot, 5), TOMORROW, TimeSlot.MORNING);
        // Skipping a step is refused and nothing changes.
        assertThrows(InvalidStateTransitionException.class,
                () -> orderService.changeOrderStatus(order.getOrderId(), OrderStatus.DELIVERED));
        assertEquals(OrderStatus.PLACED, order.getStatus());

        orderService.changeOrderStatus(order.getOrderId(), OrderStatus.OUT_FOR_DELIVERY);
        orderService.changeOrderStatus(order.getOrderId(), OrderStatus.DELIVERED);
        assertEquals(OrderStatus.DELIVERED, order.getStatus());
        // Going back, or choosing the same status, is refused.
        assertThrows(InvalidStateTransitionException.class,
                () -> orderService.changeOrderStatus(order.getOrderId(), OrderStatus.PLACED));
        assertThrows(InvalidStateTransitionException.class,
                () -> orderService.changeOrderStatus(order.getOrderId(), OrderStatus.DELIVERED));
    }

    @Test
    void adminCancelReturnsStockOnlyWhilePlaced() {
        Order order = orderService.placeOrder(customer, Map.of(carrot, 5), TOMORROW, TimeSlot.MORNING);
        orderService.changeOrderStatus(order.getOrderId(), OrderStatus.CANCELLED);
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertEquals(20, carrot.getStockQuantity());

        Order second = orderService.placeOrder(customer, Map.of(carrot, 5), TOMORROW, TimeSlot.MORNING);
        orderService.changeOrderStatus(second.getOrderId(), OrderStatus.OUT_FOR_DELIVERY);
        assertThrows(InvalidStateTransitionException.class,
                () -> orderService.changeOrderStatus(second.getOrderId(), OrderStatus.CANCELLED));
        assertEquals(15, carrot.getStockQuantity());
    }

    @Test
    void failedOrderChangesNothing() {
        assertThrows(OrderValidationException.class,
                () -> orderService.placeOrder(customer, Map.of(carrot, 1), TOMORROW, TimeSlot.MORNING));  // 500 < 2,000 minimum
        assertEquals(20, carrot.getStockQuantity());
        assertTrue(orderService.getAllOrders().isEmpty());
        assertTrue(notifications.isEmpty());
    }

    @Test
    void customerCannotCancelSomeoneElsesOrder() {
        Order order = orderService.placeOrder(customer, Map.of(carrot, 5), TOMORROW, TimeSlot.MORNING);
        Customer other = customerService.register("951234567V", "Other", "0712345678", "5 Road", "other@example.com");
        assertThrows(EntityNotFoundException.class, () -> orderService.cancelOrder(other, order.getOrderId()));
    }

    @Test
    void orderingDownToLowStockChangesStatus() {
        orderService.placeOrder(customer, Map.of(carrot, 16), TOMORROW, TimeSlot.MORNING);
        assertEquals(4, carrot.getStockQuantity());
        assertEquals(StockStatus.LOW_STOCK, carrot.getStockStatus());
    }

    // ---- Customers ----

    @Test
    void duplicateNicIsRejected() {
        assertThrows(DuplicateEntityException.class, () -> customerService.register(
                "200012345678", "Copy", "0779999999", "Elsewhere", "copy@example.com"));
    }

    @Test
    void invalidCustomerFieldsAreRejected() {
        assertThrows(ValidationException.class, () -> customerService.register("ABC", "N", "0771234567", "A", "a@b.com"));
        assertThrows(ValidationException.class, () -> customerService.register("951234568V", "", "0771234567", "A", "a@b.com"));
        assertThrows(ValidationException.class, () -> customerService.register("951234568V", "N", "077-123", "A", "a@b.com"));
        assertThrows(ValidationException.class, () -> customerService.register("951234568V", "N", "0771234567", " ", "a@b.com"));
        assertThrows(ValidationException.class, () -> customerService.register("951234568V", "N", "0771234567", "A", "a.b.com"));
    }

    @Test
    void loginIsByNicAndUnknownNicFails() {
        assertEquals(customer, customerService.login("200012345678"));
        assertThrows(EntityNotFoundException.class, () -> customerService.login("199912345678"));
    }

    @Test
    void invalidAccountUpdateChangesNothing() {
        assertThrows(ValidationException.class,
                () -> customerService.updateAccount(customer, "New Name", "0771234567", "New Address", "not-an-email"));
        assertEquals("Service Tester", customer.getFullName());
    }

    // ---- Products ----

    @Test
    void searchByNameIsPartialAndIgnoresCase() {
        assertEquals(List.of(carrot), productService.searchByName("CARR"));
        assertEquals(2, productService.searchByName("1").size());
    }

    @Test
    void searchByIdIgnoresCase() {
        assertEquals(carrot, productService.findById("Veg001"));
        assertThrows(EntityNotFoundException.class, () -> productService.findById("VEG999"));
    }

    @Test
    void productIdsAreGeneratedPerCategory() {
        assertEquals("VEG001", carrot.getProductId());
        assertEquals("VEG002", productService.nextProductId(Category.VEGETABLES));
        Product leeks = productService.addProduct("Leeks", Category.VEGETABLES, new BigDecimal("380"), 10);
        Product apple = productService.addProduct("Apple", Category.FRUITS, new BigDecimal("900"), 10);
        assertEquals("VEG002", leeks.getProductId());
        assertEquals("FRU001", apple.getProductId());
    }

    @Test
    void removedProductIdIsNeverReused() {
        productService.removeProduct("VEG001");
        assertThrows(EntityNotFoundException.class, () -> productService.findById("VEG001"));
        Product next = productService.addProduct("Beetroot", Category.VEGETABLES, new BigDecimal("300"), 10);
        assertEquals("VEG002", next.getProductId());
    }

    @Test
    void invalidProductDoesNotUseUpAnId() {
        assertThrows(ValidationException.class,
                () -> productService.addProduct("Bad Price", Category.DAIRY, BigDecimal.ZERO, 5));
        assertEquals("DAI002", productService.nextProductId(Category.DAIRY));
    }

    // ---- Invoice ----

    @Test
    void invoiceShowsCustomerItemsAndFinalAmount() {
        Order order = orderService.placeOrder(customer, Map.of(carrot, 5), TOMORROW, TimeSlot.MORNING);
        String invoice = new InvoiceService().formatInvoice(order);
        // 2,500 + delivery 300 + tax 5% of 2,500 (125) = 2,925
        assertTrue(invoice.contains("Service Tester"));
        assertTrue(invoice.contains("VEG001"));
        assertTrue(invoice.contains("2,925.00"));
    }
}
