package com.freshmart.observer;

import com.freshmart.model.Order;

/**
 * OBSERVER PATTERN - the observer interface.
 * Anything that wants to hear about order status changes implements this.
 */
public interface OrderObserver {

    /** Called by the order (the subject) every time its status changes. */
    void update(Order order);
}
