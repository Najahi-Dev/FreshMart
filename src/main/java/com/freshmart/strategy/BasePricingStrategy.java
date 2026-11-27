package com.freshmart.strategy;

import com.freshmart.util.MoneyUtil;

import java.math.BigDecimal;

/**
 * Abstract base for the category strategies (inheritance + abstraction).
 * It stores the four Table 1 values, so each concrete strategy only passes its
 * numbers to the constructor. Rates are given as percentages, for example "5" for 5%.
 */
public abstract class BasePricingStrategy implements PricingStrategy {

    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);

    private final BigDecimal deliveryFee;
    private final BigDecimal minimumOrderValue;
    private final BigDecimal discountRate;
    private final BigDecimal taxRate;

    protected BasePricingStrategy(String deliveryFee, String minimumOrderValue,
                                  String discountPercent, String taxPercent) {
        this.deliveryFee = MoneyUtil.of(deliveryFee);
        this.minimumOrderValue = MoneyUtil.of(minimumOrderValue);
        this.discountRate = new BigDecimal(discountPercent).divide(ONE_HUNDRED);
        this.taxRate = new BigDecimal(taxPercent).divide(ONE_HUNDRED);
    }

    @Override
    public BigDecimal getDeliveryFee() {
        return deliveryFee;
    }

    @Override
    public BigDecimal getMinimumOrderValue() {
        return minimumOrderValue;
    }

    @Override
    public BigDecimal getDiscountRate() {
        return discountRate;
    }

    @Override
    public BigDecimal getTaxRate() {
        return taxRate;
    }
}
