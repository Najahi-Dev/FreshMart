package com.freshmart.exception;

/**
 * Thrown when a unique key is reused, such as a second customer with the same NIC
 * or a second product with the same Product ID.
 */
public class DuplicateEntityException extends FreshMartException {

    public DuplicateEntityException(String message) {
        super(message);
    }
}
