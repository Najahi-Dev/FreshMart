package com.freshmart.observer;

import com.freshmart.builder.OrderBuilder;
import com.freshmart.exception.InvalidStateTransitionException;
import com.freshmart.model.Category;
import com.freshmart.model.Customer;
import com.freshmart.model.Order;
import com.freshmart.model.Product;
import com.freshmart.model.TimeSlot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks that observers hear every status change, with the exact message format. */
class OrderObserverTest {

    private final List<String> messages = new ArrayList<>();
    private Order order;
    private CustomerNotifier notifier;

    @BeforeEach
    void setUp() {
        Customer customer = new Customer("200012345678", "Observer Tester", "0771234567", "3 Hill Street", "observer@example.com");
        Product apple = new Product("FRU001", "Apple", Category.FRUITS, new BigDecimal("1000"), 30);
        order = new OrderBuilder(3001)
                .customer(customer)
                .addItem(apple, 3)
                .deliveryDate(LocalDate.now().plusDays(1))
                .timeSlot(TimeSlot.AFTERNOON)
                .build();
        notifier = new CustomerNotifier(messages::add);
        order.attach(notifier);
    }

    @Test
    void notifierSendsExactMessageFormat() {
        order.notifyObservers();
        assertEquals(List.of("[NOTIFICATION] To: observer@example.com. Order #3001 is now PLACED."), messages);
    }

    @Test
    void everyStateChangeIsAnnounced() {
        order.advanceStatus();
        order.advanceStatus();
        assertEquals(List.of(
                "[NOTIFICATION] To: observer@example.com. Order #3001 is now OUT FOR DELIVERY.",
                "[NOTIFICATION] To: observer@example.com. Order #3001 is now DELIVERED."), messages);
    }

    @Test
    void cancellationIsAnnounced() {
        order.cancel();
        assertEquals(List.of("[NOTIFICATION] To: observer@example.com. Order #3001 is now CANCELLED."), messages);
    }

    @Test
    void refusedTransitionSendsNoNotification() {
        order.advanceStatus();
        messages.clear();
        assertThrows(InvalidStateTransitionException.class, order::cancel);
        assertTrue(messages.isEmpty());
    }

    @Test
    void allAttachedObserversAreNotified() {
        List<Integer> secondObserver = new ArrayList<>();
        order.attach(updated -> secondObserver.add(updated.getOrderId()));
        order.advanceStatus();
        assertEquals(1, messages.size());
        assertEquals(List.of(3001), secondObserver);
    }

    @Test
    void sameObserverIsNotAttachedTwice() {
        order.attach(notifier);
        order.advanceStatus();
        assertEquals(1, messages.size());
    }

    @Test
    void detachedObserverIsNotNotified() {
        order.detach(notifier);
        order.advanceStatus();
        assertTrue(messages.isEmpty());
    }
}
