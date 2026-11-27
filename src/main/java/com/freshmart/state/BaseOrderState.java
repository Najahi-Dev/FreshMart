package com.freshmart.state;

import com.freshmart.exception.InvalidStateTransitionException;
import com.freshmart.model.Order;

/**
 * Abstract base state: by default every action is refused with a clear message.
 * Each concrete state overrides only the actions it allows.
 */
public abstract class BaseOrderState implements OrderState {

    @Override
    public OrderState advance(Order order) {
        throw new InvalidStateTransitionException("Order #" + order.getOrderId() + " is already "
                + getStatus() + " and cannot move to another status.");
    }

    @Override
    public OrderState cancel(Order order) {
        throw new InvalidStateTransitionException("Order #" + order.getOrderId() + " is " + getStatus()
                + ". Orders can only be cancelled while they are Placed.");
    }

    @Override
    public boolean canAdvance() {
        return false;
    }

    @Override
    public boolean canCancel() {
        return false;
    }
}
