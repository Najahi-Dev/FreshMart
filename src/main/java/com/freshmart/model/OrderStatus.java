package com.freshmart.model;

/**
 * Order statuses (Assumption 1).
 * This enum is only a label for display and notifications.
 * The rules for moving between statuses live in the state package (State pattern).
 */
public enum OrderStatus {
    PLACED("Placed"),
    OUT_FOR_DELIVERY("Out for Delivery"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled");

    private final String displayName;

    OrderStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
