package com.freshmart.builder;

import com.freshmart.exception.OrderValidationException;
import com.freshmart.model.Category;
import com.freshmart.model.Customer;
import com.freshmart.model.Order;
import com.freshmart.model.OrderStatus;
import com.freshmart.model.Product;
import com.freshmart.model.StockStatus;
import com.freshmart.model.TimeSlot;
import com.freshmart.state.DeliveredState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks every order rule enforced by OrderBuilder.build(). */
class OrderBuilderTest {

    private static final LocalDate TOMORROW = LocalDate.now().plusDays(1);

    private Customer customer;
    private Product carrot;      // Vegetables 500, stock 20 (In Stock)

    @BeforeEach
    void setUp() {
        customer = new Customer("200012345678", "Test Customer", "0771234567", "1 Main Street", "test@example.com");
        carrot = new Product("VEG001", "Carrot", Category.VEGETABLES, new BigDecimal("500"), 20);
    }

    /** A builder that passes every rule: 5 x 500 = 2,500 Vegetables (minimum 2,000). */
    private OrderBuilder validBuilder() {
        return new OrderBuilder(1001)
                .customer(customer)
                .addItem(carrot, 5)
                .deliveryDate(TOMORROW)
                .timeSlot(TimeSlot.MORNING);
    }

    private static String failureReason(OrderBuilder builder) {
        return assertThrows(OrderValidationException.class, builder::build).getMessage();
    }

    @Test
    void validOrderIsBuiltInPlacedStatus() {
        Order order = validBuilder().build();
        assertEquals(1001, order.getOrderId());
        assertEquals(OrderStatus.PLACED, order.getStatus());
        assertEquals(1, order.getItems().size());
        assertEquals(TOMORROW, order.getDeliveryDate());
        assertEquals(TimeSlot.MORNING, order.getTimeSlot());
    }

    @Test
    void buildDoesNotChangeStock() {
        validBuilder().build();
        assertEquals(20, carrot.getStockQuantity());
    }

    @Test
    void orderWithoutProductsIsRejected() {
        OrderBuilder builder = new OrderBuilder(1).customer(customer).deliveryDate(TOMORROW).timeSlot(TimeSlot.MORNING);
        assertTrue(failureReason(builder).contains("at least one product"));
    }

    @Test
    void orderWithoutCustomerIsRejected() {
        assertTrue(failureReason(validBuilder().customer(null)).contains("customer"));
    }

    @Test
    void lowStockProductIsRejected() {
        carrot.setStockStatus(StockStatus.LOW_STOCK);
        assertTrue(failureReason(validBuilder()).contains("Low Stock"));
    }

    @Test
    void outOfStockProductIsRejected() {
        carrot.setStockStatus(StockStatus.OUT_OF_STOCK);
        assertTrue(failureReason(validBuilder()).contains("Out of Stock"));
    }

    @Test
    void quantityAboveStockIsRejected() {
        assertTrue(failureReason(validBuilder().addItem(carrot, 16)).contains("more than the available stock"));
    }

    @Test
    void addingSameProductTwiceMergesQuantity() {
        Order order = validBuilder().addItem(carrot, 3).build();
        assertEquals(1, order.getItems().size());
        assertEquals(8, order.getItems().get(0).getQuantity());
    }

    @Test
    void zeroQuantityIsRejected() {
        assertThrows(OrderValidationException.class, () -> validBuilder().addItem(carrot, 0));
    }

    @Test
    void missingDeliveryDateIsRejected() {
        assertTrue(failureReason(validBuilder().deliveryDate(null)).contains("delivery date"));
    }

    @Test
    void missingTimeSlotIsRejected() {
        assertTrue(failureReason(validBuilder().timeSlot(null)).contains("time slot"));
    }

    @Test
    void sameDayDeliveryIsRejected() {
        assertTrue(failureReason(validBuilder().deliveryDate(LocalDate.now())).contains("Same-day"));
    }

    @Test
    void pastDeliveryDateIsRejected() {
        assertThrows(OrderValidationException.class, validBuilder().deliveryDate(LocalDate.now().minusDays(3))::build);
    }

    @Test
    void categoryBelowMinimumOrderValueIsRejected() {
        Product milk = new Product("DAI001", "Milk", Category.DAIRY, new BigDecimal("500"), 20);
        // Vegetables 2,500 passes, but Dairy 1,000 is below its 3,000 minimum.
        String reason = failureReason(validBuilder().addItem(milk, 2));
        assertTrue(reason.contains("Dairy") && reason.contains("3,000.00"), reason);
    }

    @Test
    void newOrderMustStartAsPlaced() {
        assertTrue(failureReason(validBuilder().initialState(new DeliveredState())).contains("Placed"));
    }
}
