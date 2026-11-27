package com.freshmart.exception;

/**
 * Thrown when the input stream ends (Ctrl+D, Ctrl+Z, or a closed pipe) or the user
 * presses Ctrl+C. The main class catches it and exits cleanly instead of
 * looping or crashing.
 */
public class InputClosedException extends RuntimeException {

    public InputClosedException() {
        super("Input closed.");
    }
}
