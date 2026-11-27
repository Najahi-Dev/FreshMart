package com.freshmart.strategy;

import com.freshmart.model.Category;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** Checks the Table 1 values and the per-category bill maths. */
class PricingStrategyTest {

    private static BigDecimal money(String value) {
        return new BigDecimal(value).setScale(2);
    }

    @Test
    void everyCategoryHasAStrategy() {
        for (Category category : Category.values()) {
            assertNotNull(PricingStrategyRegistry.forCategory(category), "Missing strategy for " + category);
        }
    }

    @Test
    void table1ValuesAreCorrect() {
        assertRules(Category.VEGETABLES, "300", "2000", "0.05", "0.05");
        assertRules(Category.FRUITS, "350", "2500", "0.05", "0.05");
        assertRules(Category.DAIRY, "400", "3000", "0.08", "0.08");
        assertRules(Category.HOUSEHOLD_ESSENTIALS, "500", "4000", "0.10", "0.10");
    }

    @Test
    void vegetablesSixThousandGivesDiscount300AndTax285() {
        PricingStrategy vegetables = PricingStrategyRegistry.forCategory(Category.VEGETABLES);
        BigDecimal subtotal = money("6000");

        BigDecimal discount = vegetables.calculateDiscount(subtotal);
        BigDecimal tax = vegetables.calculateTax(subtotal.subtract(discount));

        assertEquals(money("300"), discount);
        assertEquals(money("285"), tax);           // 5% of 5,700
    }

    @Test
    void dairyFiveThousandGivesDiscount400AndTax368() {
        PricingStrategy dairy = PricingStrategyRegistry.forCategory(Category.DAIRY);
        BigDecimal subtotal = money("5000");

        BigDecimal discount = dairy.calculateDiscount(subtotal);
        BigDecimal tax = dairy.calculateTax(subtotal.subtract(discount));

        assertEquals(money("400"), discount);
        assertEquals(money("368"), tax);           // 8% of 4,600
    }

    @Test
    void amountsRoundHalfUpToTwoDecimals() {
        PricingStrategy fruits = PricingStrategyRegistry.forCategory(Category.FRUITS);
        // 5% of 10.10 = 0.505, which rounds HALF_UP to 0.51
        assertEquals(money("0.51"), fruits.calculateTax(money("10.10")));
    }

    private static void assertRules(Category category, String fee, String minimum, String discountRate, String taxRate) {
        PricingStrategy strategy = PricingStrategyRegistry.forCategory(category);
        assertEquals(money(fee), strategy.getDeliveryFee());
        assertEquals(money(minimum), strategy.getMinimumOrderValue());
        assertEquals(0, new BigDecimal(discountRate).compareTo(strategy.getDiscountRate()));
        assertEquals(0, new BigDecimal(taxRate).compareTo(strategy.getTaxRate()));
    }
}
