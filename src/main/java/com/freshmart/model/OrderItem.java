package com.freshmart.model;

import com.freshmart.util.InputValidator;
import com.freshmart.util.MoneyUtil;

import java.math.BigDecimal;

/**
 * One line of an order.
 * The name, category and unit price are copied at order time, so later admin
 * edits to the product do not change past invoices. The Product reference is
 * kept only so stock can be restored when the order is cancelled.
 */
public class OrderItem {

    private final Product product;
    private final String productId;
    private final String productName;
    private final Category category;
    private final BigDecimal unitPrice;
    private final int quantity;

    public OrderItem(Product product, int quantity) {
        this.product = product;
        this.productId = product.getProductId();
        this.productName = product.getName();
        this.category = product.getCategory();
        this.unitPrice = product.getUnitPrice();
        this.quantity = InputValidator.requirePositive(quantity, "Quantity");
    }

    public Product getProduct() {
        return product;
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public Category getCategory() {
        return category;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    /** unit price x quantity, rounded to 2 decimals. */
    public BigDecimal getLineTotal() {
        return MoneyUtil.round(unitPrice.multiply(BigDecimal.valueOf(quantity)));
    }
}
