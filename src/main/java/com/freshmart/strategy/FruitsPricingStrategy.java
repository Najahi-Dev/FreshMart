package com.freshmart.strategy;

/** Fruits: delivery fee 350, minimum order 2,500, discount 5%, tax 5%. */
public class FruitsPricingStrategy extends BasePricingStrategy {

    public FruitsPricingStrategy() {
        super("350", "2500", "5", "5");
    }
}
