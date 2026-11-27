package com.freshmart.model;

/**
 * Product categories from Table 1 of the case study.
 * The pricing rules for each category live in the strategy package, not here.
 * The ID prefix is used to generate Product IDs automatically (VEG001, FRU001, ...).
 */
public enum Category {
    VEGETABLES("Vegetables", "VEG"),
    FRUITS("Fruits", "FRU"),
    DAIRY("Dairy", "DAI"),
    HOUSEHOLD_ESSENTIALS("Household Essentials", "HOU");

    private final String displayName;
    private final String idPrefix;

    Category(String displayName, String idPrefix) {
        this.displayName = displayName;
        this.idPrefix = idPrefix;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getIdPrefix() {
        return idPrefix;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
