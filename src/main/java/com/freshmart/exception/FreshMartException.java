package com.freshmart.exception;

/**
 * Base class for all business errors in the system.
 * It is unchecked so the service code stays clean. The UI catches this one type
 * and prints a clear [ERROR] message instead of crashing.
 */
public class FreshMartException extends RuntimeException {

    public FreshMartException(String message) {
        super(message);
    }
}
