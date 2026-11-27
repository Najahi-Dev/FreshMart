package com.freshmart.model;

/**
 * Delivery time slots (Assumption 5).
 */
public enum TimeSlot {
    MORNING("09:00 AM - 12:00 PM"),
    AFTERNOON("12:00 PM - 03:00 PM"),
    EVENING("03:00 PM - 06:00 PM");

    private final String label;

    TimeSlot(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
