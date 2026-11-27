package com.freshmart.exception;

/**
 * Thrown by the console when the user leaves a required field blank or picks
 * "Back". The screen catches it and returns to the menu quietly.
 * It is not a business error, so it does not extend FreshMartException.
 */
public class ActionCancelledException extends RuntimeException {

    public ActionCancelledException() {
        super("Action cancelled.");
    }
}
