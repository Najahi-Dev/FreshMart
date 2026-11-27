package com.freshmart.decorator;

import com.freshmart.model.Category;
import com.freshmart.util.MoneyUtil;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * DECORATOR PATTERN - abstract decorator.
 *
 * Holds the wrapped bill and the lines this layer adds. By default it passes the
 * category amounts through unchanged; the discount layer overrides that.
 * Subclasses call addLine(...) in their constructor. The first line they add
 * is the summary line, and its amount is added to the running total.
 */
public abstract class BillDecorator implements Bill {

    private final Bill wrappedBill;
    // ArrayList: this layer's lines in the order they were added.
    private final List<BillLine> ownLines = new ArrayList<>();
    private BigDecimal layerAmount = MoneyUtil.round(BigDecimal.ZERO);

    protected BillDecorator(Bill wrappedBill) {
        this.wrappedBill = wrappedBill;
    }

    protected Bill getWrappedBill() {
        return wrappedBill;
    }

    /** Adds the summary line for this layer. Its amount changes the running total. */
    protected void addSummaryLine(String label, BigDecimal amount) {
        layerAmount = MoneyUtil.round(amount);
        ownLines.add(0, new BillLine(label, layerAmount, false));
    }

    /** Adds an indented detail line (one category's share). It does not change the total. */
    protected void addDetailLine(String label, BigDecimal amount) {
        ownLines.add(new BillLine(label, MoneyUtil.round(amount), true));
    }

    @Override
    public BigDecimal getTotal() {
        return wrappedBill.getTotal().add(layerAmount);
    }

    @Override
    public Map<Category, BigDecimal> getCategoryAmounts() {
        return wrappedBill.getCategoryAmounts();
    }

    @Override
    public List<BillLine> getBreakdown() {
        List<BillLine> lines = new ArrayList<>(wrappedBill.getBreakdown());
        lines.addAll(ownLines);
        return Collections.unmodifiableList(lines);
    }

    /** Shows a rate such as 0.05 as "5%". */
    protected static String percent(BigDecimal rate) {
        return rate.movePointRight(2).stripTrailingZeros().toPlainString() + "%";
    }
}
