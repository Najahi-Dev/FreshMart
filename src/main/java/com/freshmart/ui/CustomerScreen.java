package com.freshmart.ui;

import com.freshmart.exception.DuplicateEntityException;
import com.freshmart.model.Customer;
import com.freshmart.service.CustomerService;
import com.freshmart.util.InputValidator;

import java.util.List;
import java.util.Optional;

/**
 * Customer entry screen (register / login) and the logged-in customer dashboard.
 */
public class CustomerScreen extends Screen {

    private final CustomerService customerService;
    private final BrowseScreen browseScreen;
    private final OrderScreen orderScreen;
    private final OrderHistoryScreen orderHistoryScreen;

    public CustomerScreen(ConsoleIO io, MenuSelector menu, CustomerService customerService, BrowseScreen browseScreen,
                          OrderScreen orderScreen, OrderHistoryScreen orderHistoryScreen) {
        super(io, menu);
        this.customerService = customerService;
        this.browseScreen = browseScreen;
        this.orderScreen = orderScreen;
        this.orderHistoryScreen = orderHistoryScreen;
    }

    public void open() {
        while (true) {
            int choice = menu.select("Customer - Welcome", List.of("Log in with NIC", "Register", "Back"));
            if (choice == 2) {
                return;
            }
            Optional<Customer> customer = choice == 0
                    ? runForResult("Login failed", this::login)
                    : runForResult("Registration failed", this::register);
            customer.ifPresent(this::dashboard);
        }
    }

    private Customer login() {
        io.printHeader("Customer Login", "Enter your NIC. Type # to go back.");
        String nic = io.readValid("NIC: ", InputValidator::validateNic);
        return customerService.login(nic);
    }

    private Customer register() {
        io.printHeader("Customer Registration", "Type # in any field to go back.");
        String nic = io.readValid("NIC (e.g. 200012345678 or 951234567V): ", text -> {
            if (customerService.isRegistered(text)) {
                throw new DuplicateEntityException("This NIC is already registered. Please log in instead.");
            }
            return InputValidator.validateNic(text);
        });
        String fullName = io.readValid("Full name                  : ", text -> InputValidator.requireText(text, "Full name"));
        String contact = io.readValid("Contact number (10 digits) : ", InputValidator::validatePhone);
        String address = io.readValid("Delivery address           : ", text -> InputValidator.requireText(text, "Delivery address"));
        String email = io.readValid("Email                      : ", InputValidator::validateEmail);

        Customer customer = customerService.register(nic, fullName, contact, address, email);
        io.printSuccess("Welcome, " + customer.getFullName() + "! Your account has been created.");
        io.pause();
        return customer;
    }

    /**
     * Customer dashboard, grouped into three sub-menus:
     *   Shop       - browse, search
     *   My Orders  - place, history and invoices, cancel
     *   My Account - view details, update
     */
    private void dashboard(Customer customer) {
        io.setSession(() -> customer.getFullName() + " (Customer)");
        try {
            menuLoop(() -> "Customer Menu - " + customer.getFullName(), () -> "", List.of(
                    MenuOption.submenu("Shop        (browse, search)", "", () -> shopMenu(customer)),
                    MenuOption.submenu("My Orders   (place, history, invoices, cancel)", "", () -> ordersMenu(customer)),
                    MenuOption.submenu("My Account  (view, update)", "", () -> accountMenu(customer))
            ), "Logout");
        } finally {
            io.clearSession();
        }
    }

    private void shopMenu(Customer customer) {
        menuLoop(() -> "Shop - " + customer.getFullName(), () -> "", List.of(
                MenuOption.submenu("Browse products by category", "Products not shown", browseScreen::browseByCategory),
                MenuOption.submenu("Search products", "Search failed", browseScreen::search)
        ), "Back");
    }

    private void ordersMenu(Customer customer) {
        menuLoop(() -> "My Orders - " + customer.getFullName(), () -> "", List.of(
                new MenuOption("Place delivery order", "Order not placed", () -> orderScreen.placeOrder(customer)),
                new MenuOption("Order history and invoices", "History not shown", () -> orderHistoryScreen.showHistory(customer)),
                new MenuOption("Cancel an order", "Order not cancelled", () -> orderHistoryScreen.cancelOrder(customer))
        ), "Back");
    }

    private void accountMenu(Customer customer) {
        menuLoop(() -> "My Account - " + customer.getFullName(), () -> "", List.of(
                new MenuOption("View my details", "Details not shown", () -> viewDetails(customer)),
                new MenuOption("Update my account", "Account not updated", () -> updateAccount(customer))
        ), "Back");
    }

    private void viewDetails(Customer customer) {
        io.printHeader("My Account - Details", "Your NIC is your login ID and cannot be changed.");
        io.println(String.format("  %-17s: %s", "NIC", customer.getNic()));
        io.println(String.format("  %-17s: %s", "Full name", customer.getFullName()));
        io.println(String.format("  %-17s: %s", "Contact number", customer.getContactNumber()));
        io.println(String.format("  %-17s: %s", "Email", customer.getEmail()));
        io.println(String.format("  %-17s: %s", "Delivery address", customer.getDeliveryAddress()));
    }

    private void updateAccount(Customer customer) {
        io.printHeader("Update My Account - NIC " + customer.getNic(), "Press ENTER to keep the current value, or type # to go back.");
        String fullName = io.readOptional("Full name [" + customer.getFullName() + "]: ",
                text -> InputValidator.requireText(text, "Full name"), customer.getFullName());
        String contact = io.readOptional("Contact number [" + customer.getContactNumber() + "]: ",
                InputValidator::validatePhone, customer.getContactNumber());
        String address = io.readOptional("Delivery address [" + customer.getDeliveryAddress() + "]: ",
                text -> InputValidator.requireText(text, "Delivery address"), customer.getDeliveryAddress());
        String email = io.readOptional("Email [" + customer.getEmail() + "]: ",
                InputValidator::validateEmail, customer.getEmail());

        customerService.updateAccount(customer, fullName, contact, address, email);
        io.printSuccess("Your account has been updated.");
    }
}
