package com.freshmart.strategy;

/** Vegetables: delivery fee 300, minimum order 2,000, discount 5%, tax 5%. */
public class VegetablesPricingStrategy extends BasePricingStrategy {

    public VegetablesPricingStrategy() {
        super("300", "2000", "5", "5");
    }
}
