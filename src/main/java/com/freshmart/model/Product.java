package com.freshmart.model;

import com.freshmart.exception.ValidationException;
import com.freshmart.util.InputValidator;
import com.freshmart.util.MoneyUtil;

import java.math.BigDecimal;

/**
 * A grocery product. All fields are private and every change goes through a
 * validating setter (encapsulation).
 *
 * Stock status rule: when the quantity changes, the status is worked out again
 * (0 = Out of Stock, 1 to LOW_STOCK_THRESHOLD = Low Stock, otherwise In Stock).
 * An admin can still set the status by hand with setStockStatus(), for example
 * to mark an item Out of Stock because of a quality problem.
 */
public class Product {

    public static final int LOW_STOCK_THRESHOLD = 5;

    private final String productId;
    private String name;
    private Category category;
    private BigDecimal unitPrice;
    private int stockQuantity;
    private StockStatus stockStatus;

    public Product(String productId, String name, Category category, BigDecimal unitPrice, int stockQuantity) {
        this.productId = InputValidator.requireText(productId, "Product ID").toUpperCase();
        setName(name);
        setCategory(category);
        setUnitPrice(unitPrice);
        setStockQuantity(stockQuantity);
    }

    public String getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = InputValidator.requireText(name, "Product name");
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        if (category == null) {
            throw new ValidationException("Category is required.");
        }
        this.category = category;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = MoneyUtil.round(InputValidator.requirePositiveAmount(unitPrice, "Unit price"));
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    /** Sets the quantity and works out the stock status again. */
    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = InputValidator.requireNonNegative(stockQuantity, "Stock quantity");
        this.stockStatus = statusFor(this.stockQuantity);
    }

    public StockStatus getStockStatus() {
        return stockStatus;
    }

    /** Manual admin override of the stock status. */
    public void setStockStatus(StockStatus stockStatus) {
        if (stockStatus == null) {
            throw new ValidationException("Stock status is required.");
        }
        this.stockStatus = stockStatus;
    }

    /** Assumption 4: stock goes down when an order is placed. */
    public void reduceStock(int quantity) {
        InputValidator.requirePositive(quantity, "Quantity");
        if (quantity > stockQuantity) {
            throw new ValidationException("Not enough stock for " + name + ". Available: " + stockQuantity + ".");
        }
        setStockQuantity(stockQuantity - quantity);
    }

    /** Assumption 4: stock goes back up when an order is cancelled. */
    public void increaseStock(int quantity) {
        setStockQuantity(stockQuantity + InputValidator.requirePositive(quantity, "Quantity"));
    }

    private static StockStatus statusFor(int quantity) {
        if (quantity == 0) {
            return StockStatus.OUT_OF_STOCK;
        }
        return quantity <= LOW_STOCK_THRESHOLD ? StockStatus.LOW_STOCK : StockStatus.IN_STOCK;
    }

    @Override
    public String toString() {
        return productId + " - " + name + " (" + category + ", LKR " + MoneyUtil.format(unitPrice) + ", " + stockStatus + ")";
    }
}
