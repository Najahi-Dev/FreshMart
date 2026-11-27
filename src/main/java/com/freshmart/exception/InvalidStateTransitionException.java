package com.freshmart.exception;

/**
 * Thrown by an order state when an action is not allowed in that state,
 * for example cancelling an order that is already Out for Delivery.
 */
public class InvalidStateTransitionException extends FreshMartException {

    public InvalidStateTransitionException(String message) {
        super(message);
    }
}
