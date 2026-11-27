package com.freshmart.strategy;

import com.freshmart.exception.EntityNotFoundException;
import com.freshmart.model.Category;

import java.util.EnumMap;
import java.util.Map;

/**
 * STRATEGY PATTERN - picks the right strategy for a category.
 *
 * EnumMap is used because the keys are enum constants. It is backed by an array
 * indexed by the enum's ordinal, so lookups are fast and it uses little memory.
 *
 * To add a new category: add the enum constant, write one strategy class,
 * and add one register(...) line below. No billing code changes.
 */
public final class PricingStrategyRegistry {

    private static final Map<Category, PricingStrategy> STRATEGIES = new EnumMap<>(Category.class);

    static {
        register(Category.VEGETABLES, new VegetablesPricingStrategy());
        register(Category.FRUITS, new FruitsPricingStrategy());
        register(Category.DAIRY, new DairyPricingStrategy());
        register(Category.HOUSEHOLD_ESSENTIALS, new HouseholdEssentialsPricingStrategy());
    }

    private PricingStrategyRegistry() {
        // static registry, no instances
    }

    private static void register(Category category, PricingStrategy strategy) {
        STRATEGIES.put(category, strategy);
    }

    public static PricingStrategy forCategory(Category category) {
        PricingStrategy strategy = STRATEGIES.get(category);
        if (strategy == null) {
            throw new EntityNotFoundException("No pricing rules registered for category: " + category);
        }
        return strategy;
    }
}
