package com.freshmart.decorator;

import com.freshmart.model.Category;
import com.freshmart.strategy.PricingStrategy;
import com.freshmart.strategy.PricingStrategyRegistry;
import com.freshmart.util.MoneyUtil;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * DECORATOR PATTERN - bill step 2: category discount.
 *
 * Assumption 7: the LKR 10,000 check uses the whole order's product total.
 * If the total is MORE than 10,000, each category subtotal gets its own
 * discount rate (taken from its pricing strategy, no if-else on category).
 */
public class DiscountDecorator extends BillDecorator {

    public static final BigDecimal DISCOUNT_THRESHOLD = MoneyUtil.of("10000");

    private final Map<Category, BigDecimal> discountedAmounts = new EnumMap<>(Category.class);

    public DiscountDecorator(Bill wrappedBill) {
        super(wrappedBill);
        Map<Category, BigDecimal> amounts = wrappedBill.getCategoryAmounts();

        if (wrappedBill.getTotal().compareTo(DISCOUNT_THRESHOLD) <= 0) {
            discountedAmounts.putAll(amounts);
            addSummaryLine("Discount (order not over LKR " + MoneyUtil.format(DISCOUNT_THRESHOLD) + ")", BigDecimal.ZERO);
            return;
        }

        BigDecimal totalDiscount = BigDecimal.ZERO;
        for (Map.Entry<Category, BigDecimal> entry : amounts.entrySet()) {
            PricingStrategy strategy = PricingStrategyRegistry.forCategory(entry.getKey());
            BigDecimal discount = strategy.calculateDiscount(entry.getValue());
            discountedAmounts.put(entry.getKey(), entry.getValue().subtract(discount));
            totalDiscount = totalDiscount.add(discount);
            addDetailLine(entry.getKey() + " @ " + percent(strategy.getDiscountRate()), discount.negate());
        }
        addSummaryLine("Discount", totalDiscount.negate());
    }

    /** Category amounts after discount; the tax layer uses these. */
    @Override
    public Map<Category, BigDecimal> getCategoryAmounts() {
        return Collections.unmodifiableMap(discountedAmounts);
    }
}
