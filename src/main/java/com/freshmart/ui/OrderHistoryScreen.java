package com.freshmart.ui;

import com.freshmart.exception.ActionCancelledException;
import com.freshmart.model.Customer;
import com.freshmart.model.Order;
import com.freshmart.service.InvoiceService;
import com.freshmart.service.OrderService;

import java.util.ArrayList;
import java.util.List;

/**
 * Customer order history, invoices and cancellation.
 */
public class OrderHistoryScreen extends Screen {

    private final OrderService orderService;
    private final InvoiceService invoiceService;

    public OrderHistoryScreen(ConsoleIO io, MenuSelector menu, OrderService orderService, InvoiceService invoiceService) {
        super(io, menu);
        this.orderService = orderService;
        this.invoiceService = invoiceService;
    }

    /** Lists the customer's orders; choosing one prints its invoice. "Back" ends the loop. */
    public void showHistory(Customer customer) {
        List<Order> orders = orderService.getOrdersFor(customer);
        if (orders.isEmpty()) {
            io.println("You have no orders yet.");
            return;
        }
        while (true) {
            Order order = chooseOrder(orders, "Order History - " + customer.getFullName(),
                    "  Select an order to view its invoice.");
            io.clearScreen();
            io.printInvoice(invoiceService.formatInvoice(order), order.getStatus());
            io.pause();
        }
    }

    /**
     * Lists all the customer's orders. Only Placed orders can be cancelled; for any
     * other order the State pattern refuses with a clear message.
     */
    public void cancelOrder(Customer customer) {
        List<Order> orders = orderService.getOrdersFor(customer);
        if (orders.isEmpty()) {
            io.println("You have no orders yet.");
            return;
        }
        Order order = chooseOrder(orders, "Cancel Order - " + customer.getFullName(),
                "  Only orders that are still Placed can be cancelled.");
        if (!confirm("Cancel Order #" + order.getOrderId() + " - Are You Sure?", "  " + TableFormatter.orderOption(order, invoiceService))) {
            throw new ActionCancelledException();
        }
        io.clearScreen();
        orderService.cancelOrder(customer, order.getOrderId());   // observer prints CANCELLED
        io.printSuccess("Order #" + order.getOrderId() + " cancelled. The stock has been returned.");
    }

    private Order chooseOrder(List<Order> orders, String title, String hint) {
        List<String> options = new ArrayList<>();
        orders.forEach(order -> options.add(TableFormatter.orderOption(order, invoiceService)
                + (order.canCancel() ? "  (can cancel)" : "")));
        options.add("Back");
        int choice = menu.select(title, Theme.muted(hint), options);
        if (choice == orders.size()) {
            throw new ActionCancelledException();
        }
        return orders.get(choice);
    }
}
