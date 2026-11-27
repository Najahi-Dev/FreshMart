package com.freshmart.strategy;

/** Dairy: delivery fee 400, minimum order 3,000, discount 8%, tax 8%. */
public class DairyPricingStrategy extends BasePricingStrategy {

    public DairyPricingStrategy() {
        super("400", "3000", "8", "8");
    }
}
