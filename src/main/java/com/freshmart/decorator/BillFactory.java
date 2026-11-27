package com.freshmart.decorator;

import com.freshmart.model.OrderItem;

import java.util.List;

/**
 * Builds the decorator chain in the exact order the brief requires:
 * product total -> discount -> delivery fee -> tax. The result is the final payable amount.
 */
public final class BillFactory {

    private BillFactory() {
        // static factory, no instances
    }

    public static Bill createBill(List<OrderItem> items) {
        Bill bill = new BaseBill(items);           // 1. product total
        bill = new DiscountDecorator(bill);        // 2. category discount if eligible
        bill = new DeliveryFeeDecorator(bill);     // 3. delivery fee
        bill = new TaxDecorator(bill);             // 4. tax by category
        return bill;                               // 5. getTotal() = final payable amount
    }
}
