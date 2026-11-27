package com.freshmart.ui;

import java.util.List;

/**
 * Start screen: Admin, Customer or Exit.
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
        List<String> options = List.of("Admin", "Customer", "Exit");
        while (true) {
            int choice = menu.select("FreshMart Grocery Delivery - Main Menu", options);
            if (choice == 0) {
                adminScreen.open();
            } else if (choice == 1) {
                customerScreen.open();
            } else if (confirm("Exit FreshMart - Are You Sure?",
                    "  All data is kept in memory only and will be lost when the program closes.")) {
                return;
            }
        }
    }
}
