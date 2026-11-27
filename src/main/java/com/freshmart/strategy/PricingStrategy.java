package com.freshmart.strategy;

import com.freshmart.util.MoneyUtil;

import java.math.BigDecimal;

/**
 * STRATEGY PATTERN - the strategy interface.
 *
 * Each product category has its own pricing rules (Table 1). Billing code asks
 * the registry for the strategy of a category and calls these methods, so it
 * never needs an if-else or switch on the category.
 */
public interface PricingStrategy {

    BigDecimal getDeliveryFee();

    BigDecimal getMinimumOrderValue();

    /** Discount rate as a fraction, for example 0.05 for 5%. */
    BigDecimal getDiscountRate();

    /** Tax rate as a fraction, for example 0.08 for 8%. */
    BigDecimal getTaxRate();

    /** Discount amount for a category subtotal, rounded HALF_UP to 2 decimals. */
    default BigDecimal calculateDiscount(BigDecimal categorySubtotal) {
        return MoneyUtil.round(categorySubtotal.multiply(getDiscountRate()));
    }

    /** Tax amount for an amount that has already been discounted, rounded HALF_UP to 2 decimals. */
    default BigDecimal calculateTax(BigDecimal taxableAmount) {
        return MoneyUtil.round(taxableAmount.multiply(getTaxRate()));
    }
}
