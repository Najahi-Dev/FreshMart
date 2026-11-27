package com.freshmart.state;

import com.freshmart.model.Order;
import com.freshmart.model.OrderStatus;

import java.util.Optional;

/**
 * STATE PATTERN - the state interface.
 *
 * Each order status is its own class, and that class decides which actions are
 * allowed. advance() and cancel() return the next state, or throw
 * InvalidStateTransitionException if the action is not allowed.
 * There is no big if-else on a status string anywhere.
 */
public interface OrderState {

    OrderStatus getStatus();

    /** The status advance() would move to, or empty if this is a final state. */
    Optional<OrderStatus> getNextStatus();

    /** Moves the order one step forward (Placed -> Out for Delivery -> Delivered). */
    OrderState advance(Order order);

    /** Cancels the order. Only allowed while Placed (Assumption 6). */
    OrderState cancel(Order order);

    boolean canCancel();

    default boolean canAdvance() {
        return getNextStatus().isPresent();
    }
}
