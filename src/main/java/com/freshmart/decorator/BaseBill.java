package com.freshmart.decorator;

import com.freshmart.model.Category;
import com.freshmart.model.OrderItem;
import com.freshmart.util.MoneyUtil;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * DECORATOR PATTERN - the concrete component.
 * Bill step 1: product total = sum of (unit price x quantity), also split by category.
 */
public class BaseBill implements Bill {

    // EnumMap keeps categories in enum order, so the invoice lines always print in the same order.
    private final Map<Category, BigDecimal> categoryAmounts = new EnumMap<>(Category.class);
    private final BigDecimal total;

    public BaseBill(List<OrderItem> items) {
        BigDecimal sum = MoneyUtil.round(BigDecimal.ZERO);
        for (OrderItem item : items) {
            categoryAmounts.merge(item.getCategory(), item.getLineTotal(), BigDecimal::add);
            sum = sum.add(item.getLineTotal());
        }
        this.total = sum;
    }

    @Override
    public BigDecimal getTotal() {
        return total;
    }

    @Override
    public Map<Category, BigDecimal> getCategoryAmounts() {
        return Collections.unmodifiableMap(categoryAmounts);
    }

    @Override
    public List<BillLine> getBreakdown() {
        return List.of(new BillLine("Product total", total, false));
    }
}
