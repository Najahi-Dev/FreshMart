package com.freshmart.ui;

import java.util.List;

/**
 * Start screen: Admin, Customer or Exit, under a short brand banner.
 */
public class MainScreen extends Screen {

    private final AdminScreen adminScreen;
    private final CustomerScreen customerScreen;

    public MainScreen(ConsoleIO io, MenuSelector menu, AdminScreen adminScreen, CustomerScreen customerScreen) {
        super(io, menu);
        this.adminScreen = adminScreen;
        this.customerScreen = customerScreen;
    }

    public void open() {
        List<String> options = List.of("Admin     (manage products, stock and orders)",
                "Customer  (shop, place and track orders)",
                "Exit");
        while (true) {
            int choice = menu.select("FreshMart Grocery Delivery - Main Menu", banner(), options);
            if (choice == 0) {
                adminScreen.open();
            } else if (choice == 1) {
                customerScreen.open();
            } else if (confirm("Exit FreshMart - Are You Sure?",
                    "  " + Theme.warning("All data is kept in memory only and will be lost when the program closes."))) {
                return;
            }
        }
    }

    private static String banner() {
        return "  " + Theme.brandBold("FreshMart") + Theme.title("  Grocery Delivery System") + "\n"
                + "  " + Theme.muted("Fresh vegetables, fruits, dairy and household essentials, delivered to your door.");
    }
}
