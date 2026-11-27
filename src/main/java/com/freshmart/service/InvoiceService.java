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
import java.util.ArrayList;
import java.util.List;

/**
 * Works out the bill (Decorator chain) and formats the invoice as a boxed document:
 *
 * +------------------------------------------------------------------------------+
 * |  FreshMart Grocery Delivery                                     TAX INVOICE  |
 * |  Fresh groceries, delivered to your door           Invoice No. INV-1001  |
 * +------------------------------------------------------------------------------+
 * |  BILL TO                               ORDER DETAILS                         |
 * |  ...customer...                        ...order no, dates, status, slot...   |
 * +------------------------------------------------------------------------------+
 * |  ID      Product   Category   Unit Price  Qty   Line Total                    |
 * +------------------------------------------------------------------------------+
 * |                  BILL SUMMARY                                 Amount (LKR)   |
 * |                  Product total / Discount / Delivery fee / Tax ...           |
 * |                  TOTAL PAYABLE (LKR)                              11,653.00   |
 * +------------------------------------------------------------------------------+
 * |  Thank you for shopping with FreshMart!                                      |
 * +------------------------------------------------------------------------------+
 *
 * The text is plain; the UI adds colours when it prints it.
 */
public class InvoiceService {

    private static final int INNER = 78;                 // width between the two "|" borders
    private static final int COLUMN = 38;                // width of each half of the Bill To / Order Details block
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("EEE dd MMM yyyy");
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
    // indent | ID | Product | Category | Unit Price | Qty | Line Total -> 77 characters, inside the 78 width
    private static final String ITEM_ROW = "  %-7s %-20s %-20s %10s %3s %10s";
    // gap | label | amount -> 18 + 44 + 14 + 2 = 78
    private static final String SUMMARY_GAP = " ".repeat(18);
    private static final String SUMMARY_ROW = SUMMARY_GAP + "%-44s%14s  ";

    /** Builds the full bill: product total -> discount -> delivery fee -> tax. */
    public Bill calculateBill(Order order) {
        return BillFactory.createBill(order.getItems());
    }

    public String formatInvoice(Order order) {
        Bill bill = calculateBill(order);
        List<String> lines = new ArrayList<>();

        // ---- Brand header ----
        lines.add(border());
        lines.add(row(spread("  FreshMart Grocery Delivery", "TAX INVOICE  ")));
        lines.add(row(spread("  Fresh groceries, delivered to your door", "Invoice No. INV-" + order.getOrderId() + "  ")));
        lines.add(border());

        // ---- Bill To | Order Details ----
        List<String> billTo = customerBlock(order.getCustomer());
        List<String> details = List.of(
                "ORDER DETAILS",
                "Order No.  : #" + order.getOrderId(),
                "Order Date : " + order.getPlacedAt().format(DATE_TIME),
                "Status     : " + order.getStatus().getDisplayName(),
                "Delivery   : " + order.getDeliveryDate().format(DATE),
                "Time Slot  : " + order.getTimeSlot().getLabel());
        for (int i = 0; i < Math.max(billTo.size(), details.size()); i++) {
            String left = i < billTo.size() ? billTo.get(i) : "";
            String right = i < details.size() ? details.get(i) : "";
            lines.add(row("  " + pad(left, COLUMN) + right));
        }
        lines.add(border());

        // ---- Items ----
        lines.add(row(String.format(ITEM_ROW, "ID", "Product", "Category", "Unit Price", "Qty", "Line Total")));
        lines.add(row("  " + TextUtil.line('-', INNER - 4)));
        for (OrderItem item : order.getItems()) {
            lines.add(row(String.format(ITEM_ROW,
                    item.getProductId(),
                    TextUtil.fit(item.getProductName(), 20),
                    item.getCategory().getDisplayName(),
                    MoneyUtil.format(item.getUnitPrice()),
                    item.getQuantity(),
                    MoneyUtil.format(item.getLineTotal()))));
        }
        lines.add(border());

        // ---- Bill summary (one summary line per Decorator layer, with its category details) ----
        lines.add(row(String.format(SUMMARY_ROW, "BILL SUMMARY", "Amount (LKR)")));
        for (BillLine line : bill.getBreakdown()) {
            String label = line.isDetail() ? "  - " + line.getLabel() : line.getLabel();
            lines.add(row(String.format(SUMMARY_ROW,
                    TextUtil.fit(label, 44), MoneyUtil.format(line.getAmount()))));
        }
        lines.add(row(SUMMARY_GAP + TextUtil.line('=', 58)));
        lines.add(row(String.format(SUMMARY_ROW, "TOTAL PAYABLE (LKR)", MoneyUtil.format(bill.getTotal()))));
        lines.add(border());

        // ---- Footer ----
        lines.add(row("  Thank you for shopping with FreshMart!"));
        lines.add(row("  Please quote order #" + order.getOrderId() + " for any questions about this delivery."));
        lines.add(border());
        return String.join("\n", lines);
    }

    /** Customer block for the left column. A long address is wrapped onto several lines. */
    private static List<String> customerBlock(Customer customer) {
        List<String> block = new ArrayList<>();
        block.add("BILL TO");
        block.add(TextUtil.fit(customer.getFullName(), COLUMN - 2));
        block.add("NIC   : " + customer.getNic());
        block.add("Phone : " + customer.getContactNumber());
        block.add(TextUtil.fit(customer.getEmail(), COLUMN - 2));
        block.addAll(TextUtil.wrap(customer.getDeliveryAddress(), COLUMN - 2));
        return block;
    }

    private static String border() {
        return "+" + TextUtil.line('-', INNER) + "+";
    }

    private static String row(String content) {
        return "|" + pad(TextUtil.fit(content, INNER), INNER) + "|";
    }

    /** Left text, then right text pushed to the right edge. */
    private static String spread(String left, String right) {
        return pad(left, INNER - right.length()) + right;
    }

    private static String pad(String text, int width) {
        return String.format("%-" + width + "s", text);
    }
}
