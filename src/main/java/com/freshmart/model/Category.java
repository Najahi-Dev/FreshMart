package com.freshmart.model;

/**
 * Product categories from Table 1 of the case study.
 * The pricing rules for each category live in the strategy package, not here,
 * so this enum carries only a display name.
 */
public enum Category {
    VEGETABLES("Vegetables"),
    FRUITS("Fruits"),
    DAIRY("Dairy"),
    HOUSEHOLD_ESSENTIALS("Household Essentials");

    private final String displayName;

    Category(String displayName) {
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
