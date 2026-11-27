package com.freshmart.decorator;

import com.freshmart.model.Category;
import com.freshmart.strategy.PricingStrategyRegistry;

import java.math.BigDecimal;

/**
 * DECORATOR PATTERN - bill step 3: delivery fee.
 * Assumption 7: the fee is charged once for each category in the order.
 * The fee is not added to the category amounts, so no tax is charged on it.
 */
public class DeliveryFeeDecorator extends BillDecorator {

    public DeliveryFeeDecorator(Bill wrappedBill) {
        super(wrappedBill);
        BigDecimal totalFee = BigDecimal.ZERO;
        for (Category category : wrappedBill.getCategoryAmounts().keySet()) {
            BigDecimal fee = PricingStrategyRegistry.forCategory(category).getDeliveryFee();
            totalFee = totalFee.add(fee);
            addDetailLine(category.getDisplayName(), fee);
        }
        addSummaryLine("Delivery fee", totalFee);
    }
}
