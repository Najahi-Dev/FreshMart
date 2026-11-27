package com.freshmart.strategy;

/** Household Essentials: delivery fee 500, minimum order 4,000, discount 10%, tax 10%. */
public class HouseholdEssentialsPricingStrategy extends BasePricingStrategy {

    public HouseholdEssentialsPricingStrategy() {
        super("500", "4000", "10", "10");
    }
}
