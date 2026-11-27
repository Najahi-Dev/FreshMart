package com.freshmart.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A delivery order.
 * In Stage 4 this class becomes the Observer subject and gets its State object.
 * In Stage 5 the order builder becomes the only way to create an Order.
 */
public class Order {

    private final int orderId;
    private final Customer customer;
    // ArrayList: keeps items in the order they were added, which is also the
    // order the invoice prints them in. We only add and loop, never search by key.
    private final List<OrderItem> items;
    private final LocalDate deliveryDate;
    private final TimeSlot timeSlot;
    private final LocalDateTime placedAt;

    public Order(int orderId, Customer customer, List<OrderItem> items, LocalDate deliveryDate, TimeSlot timeSlot) {
        this.orderId = orderId;
        this.customer = customer;
        this.items = new ArrayList<>(items);
        this.deliveryDate = deliveryDate;
        this.timeSlot = timeSlot;
        this.placedAt = LocalDateTime.now();
    }

    public int getOrderId() {
        return orderId;
    }

    public Customer getCustomer() {
        return customer;
    }

    /** Read-only view so callers cannot change the items after the order is built. */
    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public TimeSlot getTimeSlot() {
        return timeSlot;
    }

    public LocalDateTime getPlacedAt() {
        return placedAt;
    }
}
