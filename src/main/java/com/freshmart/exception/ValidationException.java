package com.freshmart.exception;

/**
 * Thrown when user input breaks a field rule
 * (empty value, bad NIC, bad email, bad phone, negative price and so on).
 */
public class ValidationException extends FreshMartException {

    public ValidationException(String message) {
        super(message);
    }
}
