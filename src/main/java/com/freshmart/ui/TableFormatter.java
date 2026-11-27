package com.freshmart.ui;

import com.freshmart.model.Order;
import com.freshmart.model.Product;
import com.freshmart.service.InvoiceService;
import com.freshmart.util.MoneyUtil;
import com.freshmart.util.TextUtil;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Builds the aligned text tables used by the screens.
 * Each cell is padded first and coloured afterwards, so colour codes never break the column widths.
 */
public final class TableFormatter {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final String INDENT = "  ";
    // ID | Name | Category | Price | Stock | then the coloured Status
    private static final String PRODUCT_ROW = "%-7s %-22s %-20s %10s %5s  ";
    // Order | Customer | Delivery | Time Slot | then the coloured Status | Total
    private static final String ORDER_ROW = "%-6s %-18s %-11s %-19s ";
    private static final int STATUS_WIDTH = 16;

    private TableFormatter() {
        // static helper, no instances
    }

    public static String productTable(List<Product> products) {
        if (products.isEmpty()) {
            return INDENT + Theme.muted("(no products)");
        }
        String header = String.format(PRODUCT_ROW, "ID", "Name", "Category", "Price", "Stock") + "Status";
        StringBuilder table = new StringBuilder(headerLines(header));
        for (Product product : products) {
            table.append(INDENT).append(String.format(PRODUCT_ROW,
                    product.getProductId(),
                    TextUtil.fit(product.getName(), 22),
                    product.getCategory().getDisplayName(),
                    MoneyUtil.format(product.getUnitPrice()),
                    product.getStockQuantity()))
                 .append(Theme.stockStatus(product.getStockStatus(), product.getStockStatus().getDisplayName()))
                 .append('\n');
        }
        return table.toString().stripTrailing();
    }

    /** One-line product label for menus (kept plain so the highlight bar stays clean). */
    public static String productOption(Product product) {
        return String.format("%-7s %-22s LKR %10s  %s (%d)",
                product.getProductId(),
                TextUtil.fit(product.getName(), 22),
                MoneyUtil.format(product.getUnitPrice()),
                product.getStockStatus().getDisplayName(),
                product.getStockQuantity());
    }

    public static String orderTable(List<Order> orders, InvoiceService invoiceService) {
        if (orders.isEmpty()) {
            return INDENT + Theme.muted("(no orders)");
        }
        String header = String.format(ORDER_ROW, "Order", "Customer", "Delivery", "Time Slot")
                + String.format("%-" + STATUS_WIDTH + "s %12s", "Status", "Total (LKR)");
        StringBuilder table = new StringBuilder(headerLines(header));
        for (Order order : orders) {
            table.append(INDENT).append(String.format(ORDER_ROW,
                    "#" + order.getOrderId(),
                    TextUtil.fit(order.getCustomer().getFullName(), 18),
                    order.getDeliveryDate().format(DATE),
                    order.getTimeSlot().getLabel()))
                 .append(Theme.orderStatus(order.getStatus(),
                         String.format("%-" + STATUS_WIDTH + "s", order.getStatus().getDisplayName())))
                 .append(String.format(" %12s", MoneyUtil.format(invoiceService.calculateBill(order).getTotal())))
                 .append('\n');
        }
        return table.toString().stripTrailing();
    }

    /** One-line order label for menus (kept plain so the highlight bar stays clean). */
    public static String orderOption(Order order, InvoiceService invoiceService) {
        return String.format("#%d  %s  %-19s  %-16s LKR %s",
                order.getOrderId(),
                order.getDeliveryDate().format(DATE),
                order.getTimeSlot().getLabel(),
                order.getStatus().getDisplayName(),
                MoneyUtil.format(invoiceService.calculateBill(order).getTotal()));
    }

    /** Cyan header row and a grey line under it. */
    private static String headerLines(String header) {
        return INDENT + Theme.heading(header) + '\n'
                + INDENT + Theme.muted(TextUtil.line('-', header.length())) + '\n';
    }
}
