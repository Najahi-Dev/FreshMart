package com.freshmart.service;

import com.freshmart.builder.OrderBuilder;
import com.freshmart.exception.EntityNotFoundException;
import com.freshmart.model.Customer;
import com.freshmart.model.Order;
import com.freshmart.model.OrderItem;
import com.freshmart.model.Product;
import com.freshmart.model.TimeSlot;
import com.freshmart.observer.OrderObserver;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
        order.cancel();                         // State pattern: throws if not allowed
        for (OrderItem item : order.getItems()) {
            item.getProduct().increaseStock(item.getQuantity());   // Assumption 4
        }
    }

    /** Admin: Placed -> Out for Delivery -> Delivered (Assumption 10). */
    public void advanceOrderStatus(int orderId) {
        findById(orderId).advanceStatus();      // State pattern: throws if not allowed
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

    public List<Order> getAdvanceableOrders() {
        return orders.stream().filter(Order::canAdvance).toList();
    }

    public List<Order> getAllOrders() {
        return List.copyOf(orders);
    }
}
