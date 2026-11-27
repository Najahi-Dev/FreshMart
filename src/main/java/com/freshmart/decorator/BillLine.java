package com.freshmart.decorator;

import java.math.BigDecimal;

/**
 * One line in a bill breakdown.
 * A summary line ("Discount", "Tax", ...) holds the total for its layer.
 * A detail line shows one category's share of that layer and is printed indented.
 */
public class BillLine {

    private final String label;
    private final BigDecimal amount;
    private final boolean detail;

    public BillLine(String label, BigDecimal amount, boolean detail) {
        this.label = label;
        this.amount = amount;
        this.detail = detail;
    }

    public String getLabel() {
        return label;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public boolean isDetail() {
        return detail;
    }
}
