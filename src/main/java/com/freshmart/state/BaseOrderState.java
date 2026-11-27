package com.freshmart.state;

import com.freshmart.exception.InvalidStateTransitionException;
import com.freshmart.model.Order;
import com.freshmart.model.OrderStatus;

import java.util.Optional;

/**
 * Abstract base state: by default every action is refused with a clear message
 * and there is no next status (a final state). Each concrete state overrides
 * only what it allows.
 */
public abstract class BaseOrderState implements OrderState {

    @Override
    public Optional<OrderStatus> getNextStatus() {
        return Optional.empty();
    }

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
    public boolean canCancel() {
        return false;
    }
}
