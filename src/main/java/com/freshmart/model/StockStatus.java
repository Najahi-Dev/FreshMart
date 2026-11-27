package com.freshmart.model;

/**
 * Stock status of a product.
 * Assumption 2: only IN_STOCK products can be ordered.
 */
public enum StockStatus {
    IN_STOCK("In Stock"),
    LOW_STOCK("Low Stock"),
    OUT_OF_STOCK("Out of Stock");

    private final String displayName;

    StockStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /** True only for IN_STOCK (Assumption 2). */
    public boolean isOrderable() {
        return this == IN_STOCK;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
