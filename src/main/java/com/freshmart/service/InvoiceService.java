package com.freshmart.service;

import com.freshmart.decorator.Bill;
import com.freshmart.decorator.BillFactory;
import com.freshmart.decorator.BillLine;
import com.freshmart.model.Customer;
import com.freshmart.model.Order;
import com.freshmart.model.OrderItem;
import com.freshmart.util.MoneyUtil;
import com.freshmart.util.TextUtil;

import java.time.format.DateTimeFormatter;

/**
 * Works out the bill (Decorator chain) and formats the invoice text.
 */
public class InvoiceService {

    private static final int WIDTH = 78;
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
    // ID | Name | Category | Unit Price | Qty | Line Total  -> 78 characters wide
    private static final String ITEM_ROW = "%-7s %-20s %-20s %10s %4s %12s";
    private static final String AMOUNT_ROW = "%-62s %15s";

    /** Builds the full bill: product total -> discount -> delivery fee -> tax. */
    public Bill calculateBill(Order order) {
        return BillFactory.createBill(order.getItems());
    }

    public String formatInvoice(Order order) {
        Bill bill = calculateBill(order);
        Customer customer = order.getCustomer();
        String doubleLine = TextUtil.line('=', WIDTH);
        String singleLine = TextUtil.line('-', WIDTH);
        StringBuilder text = new StringBuilder();

        text.append(doubleLine).append('\n')
            .append(TextUtil.center("FRESHMART GROCERY DELIVERY - INVOICE", WIDTH)).append('\n')
            .append(doubleLine).append('\n');

        appendPair(text, "Order No.", "#" + order.getOrderId(), "Status", order.getStatus().getDisplayName());
        appendPair(text, "Order Date", order.getPlacedAt().format(DATE_TIME), "Delivery", order.getDeliveryDate().format(DATE));
        appendPair(text, "", "", "Time Slot", order.getTimeSlot().getLabel());

        text.append(singleLine).append('\n').append("CUSTOMER DETAILS\n");
        appendField(text, "NIC", customer.getNic());
        appendField(text, "Name", customer.getFullName());
        appendField(text, "Contact", customer.getContactNumber());
        appendField(text, "Email", customer.getEmail());
        appendField(text, "Address", customer.getDeliveryAddress());

        text.append(singleLine).append('\n')
            .append(String.format(ITEM_ROW, "ID", "Product", "Category", "Unit Price", "Qty", "Line Total")).append('\n')
            .append(singleLine).append('\n');
        for (OrderItem item : order.getItems()) {
            text.append(String.format(ITEM_ROW,
                    item.getProductId(),
                    TextUtil.fit(item.getProductName(), 20),
                    item.getCategory().getDisplayName(),
                    MoneyUtil.format(item.getUnitPrice()),
                    item.getQuantity(),
                    MoneyUtil.format(item.getLineTotal()))).append('\n');
        }

        text.append(singleLine).append('\n')
            .append(String.format(AMOUNT_ROW, "BILL BREAKDOWN", "Amount (LKR)")).append('\n');
        for (BillLine line : bill.getBreakdown()) {
            String label = line.isDetail() ? "    " + line.getLabel() : line.getLabel();
            text.append(String.format(AMOUNT_ROW, label, MoneyUtil.format(line.getAmount()))).append('\n');
        }

        text.append(doubleLine).append('\n')
            .append(String.format(AMOUNT_ROW, "FINAL PAYABLE AMOUNT (LKR)", MoneyUtil.format(bill.getTotal()))).append('\n')
            .append(doubleLine);
        return text.toString();
    }

    private static void appendField(StringBuilder text, String label, String value) {
        text.append(String.format("%-12s: %s%n", label, value));
    }

    private static void appendPair(StringBuilder text, String leftLabel, String leftValue,
                                   String rightLabel, String rightValue) {
        String left = leftLabel.isEmpty() ? "" : String.format("%-12s: %s", leftLabel, leftValue);
        text.append(String.format("%-40s%-10s: %s%n", left, rightLabel, rightValue));
    }
}
