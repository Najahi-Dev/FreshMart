package com.freshmart.service;

import com.freshmart.model.Category;
import com.freshmart.model.Customer;
import com.freshmart.model.Order;
import com.freshmart.model.Product;
import com.freshmart.model.TimeSlot;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Loads sample products, customers and orders at start-up (storage is in memory only).
 * The data includes Low Stock and Out of Stock items so the stock rules can be shown.
 */
public final class SampleDataLoader {

    private SampleDataLoader() {
        // static loader, no instances
    }

    public static void load(ProductService products, CustomerService customers, OrderService orders) {
        loadProducts(products);
        Customer nimal = customers.register("200012345678", "Nimal Perera", "0771234567",
                "12 Galle Road, Colombo 03", "nimal.perera@example.com");
        Customer kamala = customers.register("951234567V", "Kamala Silva", "0712345678",
                "45 Kandy Road, Kadawatha", "kamala.silva@example.com");
        loadOrders(products, orders, nimal, kamala);
    }

    private static void loadProducts(ProductService products) {
        // Product IDs are generated automatically in this order: VEG001-VEG005, FRU001-FRU005, ...
        // Stock 1-5 becomes Low Stock and 0 becomes Out of Stock automatically.
        products.addProduct("Carrot 1kg", Category.VEGETABLES, money("450"), 50);
        products.addProduct("Leeks 1kg", Category.VEGETABLES, money("380"), 40);
        products.addProduct("Tomato 1kg", Category.VEGETABLES, money("520"), 30);
        products.addProduct("Green Beans 1kg", Category.VEGETABLES, money("600"), 4);
        products.addProduct("Potato 1kg", Category.VEGETABLES, money("350"), 60);

        products.addProduct("Banana (Ambul) 1kg", Category.FRUITS, money("400"), 40);
        products.addProduct("Mango (TJC) 1kg", Category.FRUITS, money("900"), 25);
        products.addProduct("Papaya 1kg", Category.FRUITS, money("300"), 0);
        products.addProduct("Red Apple 1kg", Category.FRUITS, money("1400"), 30);
        products.addProduct("Pineapple", Category.FRUITS, money("650"), 20);

        products.addProduct("Fresh Milk 1L", Category.DAIRY, money("520"), 50);
        products.addProduct("Yoghurt 4 Pack", Category.DAIRY, money("480"), 40);
        products.addProduct("Cheddar Cheese 200g", Category.DAIRY, money("1350"), 20);
        products.addProduct("Butter 200g", Category.DAIRY, money("980"), 3);
        products.addProduct("Buffalo Curd 1L", Category.DAIRY, money("750"), 15);

        products.addProduct("Laundry Detergent 1kg", Category.HOUSEHOLD_ESSENTIALS, money("1250"), 30);
        products.addProduct("Dishwash Liquid 500ml", Category.HOUSEHOLD_ESSENTIALS, money("450"), 40);
        products.addProduct("Toilet Paper 10 Rolls", Category.HOUSEHOLD_ESSENTIALS, money("1600"), 25);
        products.addProduct("Floor Cleaner 1L", Category.HOUSEHOLD_ESSENTIALS, money("890"), 20);
        products.addProduct("Garbage Bags 30 Pack", Category.HOUSEHOLD_ESSENTIALS, money("520"), 0);
    }

    private static void loadOrders(ProductService products, OrderService orders, Customer nimal, Customer kamala) {
        LocalDate tomorrow = LocalDate.now().plusDays(1);

        // LinkedHashMap keeps the cart in the order items were added.
        Map<Product, Integer> nimalCart = new LinkedHashMap<>();
        nimalCart.put(products.findById("VEG001"), 6);      // 2,700 Vegetables
        nimalCart.put(products.findById("DAI001"), 6);      // 3,120 Dairy
        orders.placeOrder(nimal, nimalCart, tomorrow, TimeSlot.MORNING);

        Map<Product, Integer> kamalaCart = new LinkedHashMap<>();
        kamalaCart.put(products.findById("HOU001"), 4);     // 5,000 Household
        kamalaCart.put(products.findById("FRU004"), 5);     // 7,000 Fruits -> over 10,000, discount applies
        Order kamalaOrder = orders.placeOrder(kamala, kamalaCart, tomorrow, TimeSlot.AFTERNOON);
        orders.advanceOrderStatus(kamalaOrder.getOrderId());  // Out for Delivery, so it cannot be cancelled
    }

    private static BigDecimal money(String amount) {
        return new BigDecimal(amount);
    }
}
