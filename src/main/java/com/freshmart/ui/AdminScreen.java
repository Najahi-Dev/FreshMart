package com.freshmart.ui;

import com.freshmart.exception.ActionCancelledException;
import com.freshmart.exception.ValidationException;
import com.freshmart.model.Category;
import com.freshmart.model.Order;
import com.freshmart.model.OrderStatus;
import com.freshmart.model.Product;
import com.freshmart.model.StockStatus;
import com.freshmart.service.InvoiceService;
import com.freshmart.service.OrderService;
import com.freshmart.service.ProductService;
import com.freshmart.util.InputValidator;
import com.freshmart.util.MoneyUtil;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Admin features, grouped into three sub-menus:
 *   Products - add, update, remove
 *   Stock    - inventory by category, stock alerts, quantity, status
 *   Orders   - all orders, invoices, move an order forward
 */
public class AdminScreen extends Screen {

    // Assumption 9: admin login is a simple fixed password.
    private static final String ADMIN_PASSWORD = "admin123";
    private static final String TITLE = "Admin Menu";

    private final ProductService productService;
    private final OrderService orderService;
    private final InvoiceService invoiceService;
    private final ProductPicker productPicker;

    public AdminScreen(ConsoleIO io, MenuSelector menu, ProductService productService, OrderService orderService,
                       InvoiceService invoiceService, ProductPicker productPicker) {
        super(io, menu);
        this.productService = productService;
        this.orderService = orderService;
        this.invoiceService = invoiceService;
        this.productPicker = productPicker;
    }

    public void open() {
        io.printHeader("Admin Login", "Enter the admin password to continue. Type # to go back.");
        Optional<Boolean> loggedIn = runForResult("Admin login failed", () -> {
            if (!ADMIN_PASSWORD.equals(io.readPassword("Admin password: "))) {
                throw new ValidationException("Incorrect password.");
            }
            return true;
        });
        if (loggedIn.isEmpty()) {
            return;
        }
        io.setSession(() -> "Administrator");
        try {
            menuLoop(() -> TITLE + " - Administrator", () -> "", List.of(
                    MenuOption.submenu("Products  (add, update, remove)", "", this::productsMenu),
                    MenuOption.submenu("Stock     (inventory, alerts, quantity, status)", "", this::stockMenu),
                    MenuOption.submenu("Orders    (view, invoices, update status)", "", this::ordersMenu)
            ), "Logout");
        } finally {
            io.clearSession();
        }
    }

    // ---- Sub-menus ----

    private void productsMenu() {
        menuLoop(() -> TITLE + " - Products", () -> "", List.of(
                new MenuOption("Add product", "Product not added", this::addProduct),
                new MenuOption("Update product details", "Product not updated", this::updateProduct),
                new MenuOption("Remove product", "Product not removed", this::removeProduct)
        ), "Back");
    }

    private void stockMenu() {
        menuLoop(() -> TITLE + " - Stock", () -> "", List.of(
                new MenuOption("View inventory by category", "Inventory not shown", this::viewInventory),
                new MenuOption("View stock alerts (Low / Out of Stock)", "Alerts not shown", this::viewStockAlerts),
                new MenuOption("Update stock quantity", "Stock not updated", this::updateStockQuantity),
                new MenuOption("Update stock status", "Stock status not updated", this::updateStockStatus)
        ), "Back");
    }

    private void ordersMenu() {
        menuLoop(() -> TITLE + " - Orders", () -> "", List.of(
                new MenuOption("View all orders", "Orders not shown", this::viewAllOrders),
                new MenuOption("View order invoice", "Invoice not shown", this::viewOrderInvoice),
                new MenuOption("Update order status", "Order status not updated", this::updateOrderStatus)
        ), "Back");
    }

    // ---- Products ----

    private void addProduct() {
        io.printHeader("Add Product", "The Product ID is generated automatically. Type # in any field to go back.");
        String name = io.readValid("Name            : ", text -> InputValidator.requireText(text, "Name"));
        Category category = chooseCategory("Add Product - Category for " + name);
        io.printHeader("Add Product - " + name + " (" + category + ")",
                "New Product ID: " + productService.nextProductId(category) + ". Type # in any field to go back.");
        BigDecimal price = io.readValid("Unit price (LKR): ", text -> InputValidator.parseAmount(text, "Unit price"));
        int quantity = io.readValid("Stock quantity  : ", text -> InputValidator.requireNonNegative(
                InputValidator.parseWholeNumber(text, "Stock quantity"), "Stock quantity"));

        Product product = productService.addProduct(name, category, price, quantity);
        io.printSuccess("Product added: " + product);
    }

    private void updateProduct() {
        Product product = productPicker.pick("Update Product");
        io.printHeader("Update Product - " + product.getProductId(),
                "Press ENTER to keep the current value, or type # to go back.");
        String name = io.readOptional("Name [" + product.getName() + "]: ",
                text -> InputValidator.requireText(text, "Name"), product.getName());
        BigDecimal price = io.readOptional("Unit price [" + MoneyUtil.format(product.getUnitPrice()) + "]: ",
                text -> InputValidator.parseAmount(text, "Unit price"), product.getUnitPrice());
        Category category = chooseCategory("Update Product - Category (now " + product.getCategory() + ")");

        productService.updateProduct(product.getProductId(), name, category, price);
        io.clearScreen();
        io.printSuccess("Product updated: " + product);
    }

    private void removeProduct() {
        Product product = productPicker.pick("Remove Product");
        if (!confirm("Remove Product - Are You Sure?", "  " + product)) {
            throw new ActionCancelledException();
        }
        io.clearScreen();
        productService.removeProduct(product.getProductId());
        io.printSuccess("Product " + product.getProductId() + " removed.");
    }

    // ---- Stock ----

    private void viewInventory() {
        io.printHeader("Inventory by Category", "Stock 0 = Out of Stock, 1-" + Product.LOW_STOCK_THRESHOLD
                + " = Low Stock. Only In Stock products can be ordered.");
        for (Category category : Category.values()) {
            io.printSection(category.getDisplayName());
            io.println(TableFormatter.productTable(productService.getByCategory(category)) + "\n");
        }
    }

    private void viewStockAlerts() {
        List<Product> alerts = productService.getStockAlerts();
        io.printHeader("Stock Alerts", alerts.size() + " product(s) cannot be ordered until restocked.");
        io.println(TableFormatter.productTable(alerts));
    }

    private void updateStockQuantity() {
        Product product = productPicker.pick("Update Stock Quantity");
        io.printHeader("Update Stock Quantity - " + product.getProductId(), product.getName() + " has "
                + product.getStockQuantity() + " units (" + product.getStockStatus() + "). Type # to go back.");
        int quantity = io.readValid("New stock quantity: ", text -> InputValidator.requireNonNegative(
                InputValidator.parseWholeNumber(text, "Stock quantity"), "Stock quantity"));
        productService.updateStockQuantity(product.getProductId(), quantity);
        io.printSuccess("Stock updated. " + product.getName() + " now has " + quantity
                + " units (" + product.getStockStatus() + ").");
    }

    private void updateStockStatus() {
        Product product = productPicker.pick("Update Stock Status");
        StockStatus[] statuses = StockStatus.values();
        List<String> options = new ArrayList<>();
        for (StockStatus status : statuses) {
            options.add(status.getDisplayName());
        }
        options.add("Back");
        int choice = menu.select("Update Stock Status - " + product.getProductId(),
                "  " + product + "\n  Only In Stock products can be ordered.", options);
        if (choice == statuses.length) {
            throw new ActionCancelledException();
        }
        productService.updateStockStatus(product.getProductId(), statuses[choice]);
        io.clearScreen();
        io.printSuccess(product.getName() + " is now " + statuses[choice] + ".");
    }

    // ---- Orders ----

    private void viewAllOrders() {
        io.printHeader("All Orders", orderService.getAllOrders().size() + " order(s), oldest first.");
        io.println(TableFormatter.orderTable(orderService.getAllOrders(), invoiceService));
    }

    private void viewOrderInvoice() {
        Order order = chooseOrder(orderService.getAllOrders(), "View Order Invoice - Select an Order",
                "  Select an order to see its full invoice.");
        io.clearScreen();
        io.printInvoice(invoiceService.formatInvoice(order), order.getStatus());
    }

    /** Step 1: pick an order. Step 2: pick the new status from all four. */
    private void updateOrderStatus() {
        Order order = chooseOrder(orderService.getAllOrders(), "Update Order Status - Select an Order",
                "  Select an order to see its status options.");
        OrderStatus[] statuses = OrderStatus.values();
        List<String> options = new ArrayList<>();
        for (OrderStatus status : statuses) {
            options.add(String.format("%-18s %s", status.getDisplayName(), statusTag(order, status)));
        }
        options.add("Back");

        int choice = menu.select("Update Order Status - Order #" + order.getOrderId(), orderSummary(order), options);
        if (choice == statuses.length) {
            throw new ActionCancelledException();
        }
        OrderStatus target = statuses[choice];
        if (target == OrderStatus.CANCELLED && order.canCancel()
                && !confirm("Cancel Order #" + order.getOrderId() + " - Are You Sure?",
                        "  " + Theme.warning("The order will be cancelled and its stock returned to inventory."))) {
            throw new ActionCancelledException();
        }

        io.clearScreen();
        orderService.changeOrderStatus(order.getOrderId(), target);   // State pattern decides; observer notifies
        io.printSuccess("Order #" + order.getOrderId() + " is now " + order.getStatus() + ".");
    }

    /** Short note next to each status option. */
    private static String statusTag(Order order, OrderStatus status) {
        if (status == order.getStatus()) {
            return "(current status)";
        }
        if (order.getNextStatus().filter(next -> next == status).isPresent()) {
            return "(next step)";
        }
        if (status == OrderStatus.CANCELLED && order.canCancel()) {
            return "(cancel order, stock is returned)";
        }
        return "(not allowed)";
    }

    private String orderSummary(Order order) {
        return "  " + Theme.heading("Order #" + order.getOrderId()) + "   " + order.getCustomer().getFullName()
                + "   " + order.getDeliveryDate().format(DateTimeFormatter.ofPattern("EEE dd MMM yyyy"))
                + ", " + order.getTimeSlot()
                + "   LKR " + MoneyUtil.format(invoiceService.calculateBill(order).getTotal()) + "\n"
                + "  Current status: " + Theme.orderStatus(order.getStatus(), order.getStatus().getDisplayName()) + "\n\n"
                + "  " + Theme.muted("Flow: Placed -> Out for Delivery -> Delivered. Cancelled is allowed only while Placed.");
    }

    // ---- Helpers ----

    private Order chooseOrder(List<Order> orders, String title, String hint) {
        if (orders.isEmpty()) {
            io.println("There are no orders to show here.");
            io.pause();
            throw new ActionCancelledException();
        }
        List<String> options = new ArrayList<>();
        orders.forEach(order -> options.add(TableFormatter.orderOption(order, invoiceService)
                + "  " + order.getCustomer().getFullName()));
        options.add("Back");
        int choice = menu.select(title, Theme.muted(hint), options);
        if (choice == orders.size()) {
            throw new ActionCancelledException();
        }
        return orders.get(choice);
    }

    private Category chooseCategory(String title) {
        Category[] categories = Category.values();
        List<String> options = new ArrayList<>();
        for (Category category : categories) {
            options.add(category.getDisplayName());
        }
        options.add("Back");
        int choice = menu.select(title, options);
        if (choice == categories.length) {
            throw new ActionCancelledException();
        }
        return categories[choice];
    }
}
