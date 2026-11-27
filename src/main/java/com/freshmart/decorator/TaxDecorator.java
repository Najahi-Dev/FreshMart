package com.freshmart.decorator;

import com.freshmart.model.Category;
import com.freshmart.strategy.PricingStrategy;
import com.freshmart.strategy.PricingStrategyRegistry;
import com.freshmart.util.MoneyUtil;

import java.math.BigDecimal;
import java.util.Map;

/**
 * DECORATOR PATTERN - bill step 4: tax.
 * Assumption 7: tax is worked out per category on the discounted amount,
 * using that category's tax rate. The delivery fee is not taxed.
 */
public class TaxDecorator extends BillDecorator {

    public TaxDecorator(Bill wrappedBill) {
        super(wrappedBill);
        BigDecimal totalTax = BigDecimal.ZERO;
        for (Map.Entry<Category, BigDecimal> entry : wrappedBill.getCategoryAmounts().entrySet()) {
            PricingStrategy strategy = PricingStrategyRegistry.forCategory(entry.getKey());
            BigDecimal tax = strategy.calculateTax(entry.getValue());
            totalTax = totalTax.add(tax);
            addDetailLine(entry.getKey() + " @ " + percent(strategy.getTaxRate())
                    + " on " + MoneyUtil.format(entry.getValue()), tax);
        }
        addSummaryLine("Tax", totalTax);
    }
}
