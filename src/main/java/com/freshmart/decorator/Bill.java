package com.freshmart.decorator;

import com.freshmart.model.Category;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * DECORATOR PATTERN - the component interface.
 *
 * A bill starts as the product total (BaseBill). Each decorator wraps the bill
 * before it, changes the running total and adds its own lines to the breakdown.
 */
public interface Bill {

    /** Running total after this layer. */
    BigDecimal getTotal();

    /**
     * Product value per category after this layer. The discount layer lowers
     * these amounts; the tax layer charges tax on them.
     */
    Map<Category, BigDecimal> getCategoryAmounts();

    /** Every breakdown line so far, in the order the layers were applied. */
    List<BillLine> getBreakdown();
}
