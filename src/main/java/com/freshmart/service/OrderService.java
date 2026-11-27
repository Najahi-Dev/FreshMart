package com.freshmart.service;

import com.freshmart.builder.OrderBuilder;
import com.freshmart.exception.EntityNotFoundException;
import com.freshmart.exception.InvalidStateTransitionException;
import com.freshmart.model.Customer;
import com.freshmart.model.Order;
import com.freshmart.model.OrderItem;
import com.freshmart.model.OrderStatus;
import com.freshmart.model.Product;
import com.freshmart.model.TimeSlot;
import com.freshmart.observer.OrderObserver;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Places, cancels and moves orders forward.
 * This is where the Builder, State and Observer patterns are used together.
 */
public class OrderService {

    private static final int FIRST_ORDER_ID = 1001;

    // ArrayList: orders are kept in the order they were placed, which is the
    // order history is shown in. The list is small, so a loop to find by ID is fine.
    private final List<Order> orders = new ArrayList<>();
    private final OrderObserver customerNotifier;
    private int nextOrderId = FIRST_ORDER_ID;

    public OrderService(OrderObserver customerNotifier) {
        this.customerNotifier = customerNotifier;
    }

    /**
     * Builds the order (all rules are checked in build()), reduces stock
     * (Assumption 4), subscribes the customer notifier and announces "Placed".
     */
    public Order placeOrder(Customer customer, Map<Product, Integer> cart, LocalDate deliveryDate, TimeSlot timeSlot) {
        OrderBuilder builder = new OrderBuilder(nextOrderId)
                .customer(customer)
                .deliveryDate(deliveryDate)
                .timeSlot(timeSlot);
        cart.forEach(builder::addItem);
        Order order = builder.build();          // throws OrderValidationException if a rule fails

        for (OrderItem item : order.getItems()) {
            item.getProduct().reduceStock(item.getQuantity());
        }
        nextOrderId++;
        orders.add(order);
        order.attach(customerNotifier);
        order.notifyObservers();                // "Order #id is now PLACED"
        return order;
    }

    /** Cancels a customer's own order. The order's state refuses it unless it is Placed. */
    public void cancelOrder(Customer customer, int orderId) {
        Order order = findById(orderId);
        if (!order.getCustomer().getNic().equals(customer.getNic())) {
            throw new EntityNotFoundException("Order #" + orderId + " does not belong to you.");
        }
        cancelAndRestock(order);
    }

    /** Admin: Placed -> Out for Delivery -> Delivered (Assumption 10). */
    public void advanceOrderStatus(int orderId) {
        findById(orderId).advanceStatus();      // State pattern: throws if not allowed
    }

    /**
     * Admin: move an order to a chosen status (Assumption 10).
     * Orders move one step at a time (Placed -> Out for Delivery -> Delivered) or are
     * Cancelled while still Placed. The order's State object makes the final decision.
     */
    public void changeOrderStatus(int orderId, OrderStatus target) {
        Order order = findById(orderId);
        if (target == order.getStatus()) {
            throw new InvalidStateTransitionException("Order #" + orderId + " is already " + target + ".");
        }
        if (target == OrderStatus.CANCELLED) {
            cancelAndRestock(order);
            return;
        }
        Optional<OrderStatus> next = order.getNextStatus();
        if (next.isPresent() && next.get() != target) {
            throw new InvalidStateTransitionException("Order #" + orderId + " is " + order.getStatus()
                    + ". Orders move one step at a time, so the next status can only be " + next.get() + ".");
        }
        order.advanceStatus();                  // State pattern: throws if the order is already final
    }

    /** State pattern decides if cancelling is allowed; stock is returned only if it is (Assumption 4). */
    private void cancelAndRestock(Order order) {
        order.cancel();
        for (OrderItem item : order.getItems()) {
            item.getProduct().increaseStock(item.getQuantity());
        }
    }

    public Order findById(int orderId) {
        for (Order order : orders) {
            if (order.getOrderId() == orderId) {
                return order;
            }
        }
        throw new EntityNotFoundException("No order found with ID #" + orderId + ".");
    }

    public List<Order> getOrdersFor(Customer customer) {
        return orders.stream()
                .filter(order -> order.getCustomer().getNic().equals(customer.getNic()))
                .toList();
    }

    public List<Order> getAllOrders() {
        return List.copyOf(orders);
    }
}
