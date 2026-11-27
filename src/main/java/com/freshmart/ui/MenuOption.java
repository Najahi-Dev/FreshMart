package com.freshmart.ui;

/**
 * One menu entry: the label shown, the error context used if the action fails
 * (for example "Order not placed"), the action to run, and whether to pause
 * afterwards so the user can read the result.
 */
public record MenuOption(String label, String errorContext, Runnable action, boolean pauseAfter) {

    /** A normal action: the screen pauses afterwards so the user can read the result. */
    public MenuOption(String label, String errorContext, Runnable action) {
        this(label, errorContext, action, true);
    }

    /** An option that opens another menu; leaving that menu goes straight back, without a pause. */
    public static MenuOption submenu(String label, String errorContext, Runnable action) {
        return new MenuOption(label, errorContext, action, false);
    }
}
