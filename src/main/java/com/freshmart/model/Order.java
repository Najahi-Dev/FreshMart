package com.freshmart.model;

import com.freshmart.observer.OrderObserver;
import com.freshmart.observer.OrderSubject;
import com.freshmart.state.OrderState;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * A delivery order.
 *
 * OBSERVER PATTERN: Order is the subject. Every status change calls notifyObservers().
 * STATE PATTERN: Order is the context. It hands advance/cancel to its current
 * OrderState object, which returns the next state or throws an exception.
 *
 * Orders are created only through OrderBuilder, which checks every order rule first.
 */
public class Order implements OrderSubject {

    private final int orderId;
    private final Customer customer;
    // ArrayList: keeps items in the order they were added, which is also the
    // order the invoice prints them in. We only add and loop, never search by key.
    private final List<OrderItem> items;
    private final LocalDate deliveryDate;
    private final TimeSlot timeSlot;
    private final LocalDateTime placedAt;
    private OrderState state;
    // ArrayList: observers are notified in the order they subscribed.
    private final List<OrderObserver> observers = new ArrayList<>();

    public Order(int orderId, Customer customer, List<OrderItem> items,
                 LocalDate deliveryDate, TimeSlot timeSlot, OrderState initialState) {
        this.orderId = orderId;
        this.customer = customer;
        this.items = new ArrayList<>(items);
        this.deliveryDate = deliveryDate;
        this.timeSlot = timeSlot;
        this.placedAt = LocalDateTime.now();
        this.state = initialState;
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

    public OrderStatus getStatus() {
        return state.getStatus();
    }

    /** The status the next step would move to, or empty if the order is Delivered or Cancelled. */
    public Optional<OrderStatus> getNextStatus() {
        return state.getNextStatus();
    }

    public boolean canAdvance() {
        return state.canAdvance();
    }

    public boolean canCancel() {
        return state.canCancel();
    }

    /** Moves the order one step forward. The current state decides if this is allowed. */
    public void advanceStatus() {
        changeState(state.advance(this));
    }

    /** Cancels the order. The current state decides if this is allowed. */
    public void cancel() {
        changeState(state.cancel(this));
    }

    private void changeState(OrderState nextState) {
        this.state = nextState;
        notifyObservers();
    }

    // ---- Observer pattern: subject methods ----

    @Override
    public void attach(OrderObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void detach(OrderObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
        for (OrderObserver observer : observers) {
            observer.update(this);
        }
    }
}
