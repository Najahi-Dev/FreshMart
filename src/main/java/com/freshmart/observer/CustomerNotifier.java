package com.freshmart.observer;

import com.freshmart.model.Order;

import java.util.function.Consumer;

/**
 * OBSERVER PATTERN - concrete observer.
 * Sends the customer a notification line whenever their order status changes.
 *
 * The output target is passed in (Consumer<String>). The app passes the console;
 * tests pass a list so they can check the exact messages.
 */
public class CustomerNotifier implements OrderObserver {

    private final Consumer<String> output;

    public CustomerNotifier(Consumer<String> output) {
        this.output = output;
    }

    @Override
    public void update(Order order) {
        output.accept(String.format("[NOTIFICATION] To: %s. Order #%d is now %s.",
                order.getCustomer().getEmail(),
                order.getOrderId(),
                order.getStatus().getDisplayName().toUpperCase()));
    }
}
