package com.freshmart.state;

import com.freshmart.builder.OrderBuilder;
import com.freshmart.exception.InvalidStateTransitionException;
import com.freshmart.model.Category;
import com.freshmart.model.Customer;
import com.freshmart.model.Order;
import com.freshmart.model.OrderStatus;
import com.freshmart.model.Product;
import com.freshmart.model.TimeSlot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks the allowed and refused transitions of every order state. */
class OrderStateTest {

    private Order order;

    @BeforeEach
    void setUp() {
        Customer customer = new Customer("951234567V", "State Tester", "0712345678", "2 Lake Road", "state@example.com");
        Product soap = new Product("HOU001", "Soap Pack", Category.HOUSEHOLD_ESSENTIALS, new BigDecimal("1000"), 50);
        order = new OrderBuilder(2001)
                .customer(customer)
                .addItem(soap, 5)
                .deliveryDate(LocalDate.now().plusDays(2))
                .timeSlot(TimeSlot.EVENING)
                .build();
    }

    @Test
    void placedMovesToOutForDeliveryThenDelivered() {
        assertEquals(OrderStatus.PLACED, order.getStatus());
        order.advanceStatus();
        assertEquals(OrderStatus.OUT_FOR_DELIVERY, order.getStatus());
        order.advanceStatus();
        assertEquals(OrderStatus.DELIVERED, order.getStatus());
    }

    @Test
    void eachStateReportsItsNextStatus() {
        assertEquals(Optional.of(OrderStatus.OUT_FOR_DELIVERY), order.getNextStatus());
        order.advanceStatus();
        assertEquals(Optional.of(OrderStatus.DELIVERED), order.getNextStatus());
        order.advanceStatus();
        assertEquals(Optional.empty(), order.getNextStatus());
    }

    @Test
    void placedOrderCanBeCancelled() {
        assertTrue(order.canCancel());
        order.cancel();
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void outForDeliveryCannotBeCancelled() {
        order.advanceStatus();
        assertFalse(order.canCancel());
        InvalidStateTransitionException error = assertThrows(InvalidStateTransitionException.class, order::cancel);
        assertTrue(error.getMessage().contains("Out for Delivery"));
        assertEquals(OrderStatus.OUT_FOR_DELIVERY, order.getStatus());   // state unchanged
    }

    @Test
    void deliveredCannotBeCancelledOrAdvanced() {
        order.advanceStatus();
        order.advanceStatus();
        assertThrows(InvalidStateTransitionException.class, order::cancel);
        assertThrows(InvalidStateTransitionException.class, order::advanceStatus);
        assertFalse(order.canAdvance());
    }

    @Test
    void cancelledCannotBeCancelledAgainOrAdvanced() {
        order.cancel();
        assertThrows(InvalidStateTransitionException.class, order::cancel);
        assertThrows(InvalidStateTransitionException.class, order::advanceStatus);
        assertFalse(order.canAdvance());
        assertFalse(order.canCancel());
    }
}
