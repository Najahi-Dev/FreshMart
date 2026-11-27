package com.freshmart.exception;

/**
 * Thrown by the order builder when an order breaks a business rule
 * (no items, product not in stock, same-day delivery, minimum order value and so on).
 */
public class OrderValidationException extends FreshMartException {

    public OrderValidationException(String message) {
        super(message);
    }
}
