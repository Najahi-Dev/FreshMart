package com.freshmart;

import com.freshmart.exception.InputClosedException;
import com.freshmart.observer.CustomerNotifier;
import com.freshmart.service.CustomerService;
import com.freshmart.service.InvoiceService;
import com.freshmart.service.OrderService;
import com.freshmart.service.ProductService;
import com.freshmart.service.SampleDataLoader;
import com.freshmart.ui.AdminScreen;
import com.freshmart.ui.BrowseScreen;
import com.freshmart.ui.ConsoleIO;
import com.freshmart.ui.CustomerScreen;
import com.freshmart.ui.MainScreen;
import com.freshmart.ui.MenuSelector;
import com.freshmart.ui.OrderHistoryScreen;
import com.freshmart.ui.OrderScreen;
import com.freshmart.ui.ProductPicker;

import java.io.IOException;
import java.util.Arrays;

/**
 * Entry point. Creates the services, loads sample data and starts the menus.
 *
 * Run in a real terminal (Windows Terminal, PowerShell, cmd) for arrow-key menus:
 *     java -jar target/freshmart-delivery-1.0.0.jar
 * Use number menus (for example in an IDE console):
 *     java -jar target/freshmart-delivery-1.0.0.jar --simple
 */
public final class FreshMartApp {

    private FreshMartApp() {
        // entry point only
    }

    public static void main(String[] args) {
        boolean forceNumberMenus = Arrays.asList(args).contains("--simple");

        try (ConsoleIO io = new ConsoleIO(forceNumberMenus)) {
            ProductService productService = new ProductService();
            CustomerService customerService = new CustomerService();
            OrderService orderService = new OrderService(new CustomerNotifier(io::printNotification));
            InvoiceService invoiceService = new InvoiceService();
            SampleDataLoader.load(productService, customerService, orderService);

            MenuSelector menu = new MenuSelector(io);
            ProductPicker productPicker = new ProductPicker(io, menu, productService);
            AdminScreen adminScreen = new AdminScreen(io, menu, productService, orderService, invoiceService, productPicker);
            CustomerScreen customerScreen = new CustomerScreen(io, menu, customerService,
                    new BrowseScreen(io, menu, productService),
                    new OrderScreen(io, menu, productPicker, orderService, invoiceService),
                    new OrderHistoryScreen(io, menu, orderService, invoiceService));

            try {
                new MainScreen(io, menu, adminScreen, customerScreen).open();
                io.clearScreen();
                io.println("Thank you for using FreshMart. Goodbye!");
            } catch (InputClosedException e) {
                io.println("\nInput closed. Goodbye!");
            }
        } catch (IOException e) {
            System.err.println("Could not start the terminal: " + e.getMessage());
        }
    }
}
