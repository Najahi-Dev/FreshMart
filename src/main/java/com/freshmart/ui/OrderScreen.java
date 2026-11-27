package com.freshmart.ui;

import com.freshmart.exception.ActionCancelledException;
import com.freshmart.model.Customer;
import com.freshmart.model.Order;
import com.freshmart.model.Product;
import com.freshmart.model.TimeSlot;
import com.freshmart.service.InvoiceService;
import com.freshmart.service.OrderService;
import com.freshmart.util.InputValidator;
import com.freshmart.util.MoneyUtil;
import com.freshmart.util.TextUtil;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Place a delivery order: build a cart, choose a date and time slot, confirm.
 * All order rules are checked by OrderBuilder (through OrderService), so this
 * screen only collects the choices and shows the result.
 */
public class OrderScreen extends Screen {

    private static final int DATE_CHOICES = 7;
    private static final DateTimeFormatter DATE_LABEL = DateTimeFormatter.ofPattern("EEE dd MMM yyyy");
    private static final String CART_ROW = "  %-7s %-22s %4s x %10s = %12s";

    private final ProductPicker productPicker;
    private final OrderService orderService;
    private final InvoiceService invoiceService;

    public OrderScreen(ConsoleIO io, MenuSelector menu, ProductPicker productPicker,
                       OrderService orderService, InvoiceService invoiceService) {
        super(io, menu);
        this.productPicker = productPicker;
        this.orderService = orderService;
        this.invoiceService = invoiceService;
    }

    public void placeOrder(Customer customer) {
        // LinkedHashMap: one entry per product (adding again increases the quantity),
        // and the cart keeps the order the items were added in.
        Map<Product, Integer> cart = new LinkedHashMap<>();
        List<String> options = List.of("Add product", "Remove product", "Checkout", "Cancel and go back");

        while (true) {
            int choice = menu.select("Place Order - " + customer.getFullName(), cartSummary(cart), options);
            if (choice == 0) {
                runAction("Product not added", () -> addToCart(cart));
            } else if (choice == 1) {
                runAction("Product not removed", () -> removeFromCart(cart));
            } else if (choice == 2) {
                io.clearScreen();
                ActionResult result = runAction("Order not placed", () -> checkout(customer, cart));
                if (result == ActionResult.DONE) {
                    return;                 // the menu loop pauses so the invoice stays on screen
                }
                if (result == ActionResult.FAILED) {
                    io.pause();             // show the [ERROR] reason, then go back to the cart
                }
            } else {
                throw new ActionCancelledException();
            }
        }
    }

    private void addToCart(Map<Product, Integer> cart) {
        Product product = productPicker.pick("Add to Cart");
        io.printHeader("Add to Cart - " + product.getName(), "LKR " + MoneyUtil.format(product.getUnitPrice())
                + " each, " + product.getStockQuantity() + " available (" + product.getStockStatus() + "). Type # to go back.");
        int quantity = io.readValid("Quantity: ", text -> InputValidator.requirePositive(
                InputValidator.parseWholeNumber(text, "Quantity"), "Quantity"));
        cart.merge(product, quantity, Integer::sum);
    }

    private void removeFromCart(Map<Product, Integer> cart) {
        List<Product> products = new ArrayList<>(cart.keySet());
        List<String> options = new ArrayList<>();
        products.forEach(product -> options.add(product.getProductId() + "  " + product.getName()));
        options.add("Back");
        int choice = menu.select("Remove From Cart - Select a Product", options);
        if (choice < products.size()) {
            cart.remove(products.get(choice));
        }
    }

    private void checkout(Customer customer, Map<Product, Integer> cart) {
        LocalDate deliveryDate = chooseDeliveryDate();
        TimeSlot timeSlot = chooseTimeSlot();
        String summary = cartSummary(cart) + "\n  Delivery: " + deliveryDate.format(DATE_LABEL) + ", " + timeSlot
                + "\n  Deliver to: " + customer.getDeliveryAddress();
        if (!confirm("Confirm Order - Place This Order?", summary)) {
            throw new ActionCancelledException();
        }

        io.clearScreen();
        Order order = orderService.placeOrder(customer, cart, deliveryDate, timeSlot);  // observer prints PLACED
        io.printSuccess("Order #" + order.getOrderId() + " placed.\n");
        io.printInvoice(invoiceService.formatInvoice(order), order.getStatus());
    }

    /** Offers the next 7 days starting tomorrow, or a typed date (the builder still checks it). */
    private LocalDate chooseDeliveryDate() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        List<String> options = new ArrayList<>();
        for (int day = 0; day < DATE_CHOICES; day++) {
            options.add(tomorrow.plusDays(day).format(DATE_LABEL));
        }
        options.add("Type another date (yyyy-MM-dd)");
        options.add("Back to cart");
        int choice = menu.select("Checkout - Delivery Date", "  " + Theme.warning("Same-day delivery is not available."), options);
        if (choice < DATE_CHOICES) {
            return tomorrow.plusDays(choice);
        }
        if (choice == DATE_CHOICES + 1) {
            throw new ActionCancelledException();
        }
        io.printHeader("Checkout - Delivery Date", "Format yyyy-MM-dd, for example " + tomorrow + ". Type # to go back.");
        return io.readValid("Delivery date: ", InputValidator::parseDate);
    }

    private TimeSlot chooseTimeSlot() {
        TimeSlot[] slots = TimeSlot.values();
        List<String> options = new ArrayList<>();
        for (TimeSlot slot : slots) {
            options.add(slot.getLabel());
        }
        options.add("Back to cart");
        int choice = menu.select("Checkout - Delivery Time Slot", options);
        if (choice == slots.length) {
            throw new ActionCancelledException();
        }
        return slots[choice];
    }

    private String cartSummary(Map<Product, Integer> cart) {
        if (cart.isEmpty()) {
            return "  " + Theme.muted("Your cart is empty. Choose \"Add product\" to start.");
        }
        StringBuilder text = new StringBuilder("  " + Theme.heading("YOUR CART") + "\n");
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<Product, Integer> entry : cart.entrySet()) {
            Product product = entry.getKey();
            BigDecimal lineTotal = MoneyUtil.round(product.getUnitPrice().multiply(BigDecimal.valueOf(entry.getValue())));
            total = total.add(lineTotal);
            text.append(String.format(CART_ROW, product.getProductId(), TextUtil.fit(product.getName(), 22),
                    entry.getValue(), MoneyUtil.format(product.getUnitPrice()), MoneyUtil.format(lineTotal))).append('\n');
        }
        text.append(Theme.successBold(String.format("  %62s", "Product total: LKR " + MoneyUtil.format(total)))).append('\n');
        text.append("  ").append(Theme.muted("Discount, delivery fee and tax are added on the invoice."));
        return text.toString();
    }
}
