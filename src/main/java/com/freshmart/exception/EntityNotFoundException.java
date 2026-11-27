package com.freshmart.exception;

/**
 * Thrown when a product, customer or order cannot be found by its key.
 */
public class EntityNotFoundException extends FreshMartException {

    public EntityNotFoundException(String message) {
        super(message);
    }
}
