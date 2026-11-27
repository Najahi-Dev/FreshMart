package com.freshmart.ui;

import com.freshmart.exception.ActionCancelledException;
import com.freshmart.model.Category;
import com.freshmart.model.Product;
import com.freshmart.service.ProductService;

import java.util.ArrayList;
import java.util.List;

/**
 * Lets the user pick a product: first a category, then a product from that
 * category, or type a Product ID directly. Used by the admin and order screens.
 */
public class ProductPicker {

    private static final String ENTER_ID = "Type a Product ID";
    private static final String BACK = "Back";

    private final ConsoleIO io;
    private final MenuSelector menu;
    private final ProductService productService;

    public ProductPicker(ConsoleIO io, MenuSelector menu, ProductService productService) {
        this.io = io;
        this.menu = menu;
        this.productService = productService;
    }

    /** Returns the chosen product, or throws ActionCancelledException if the user goes back. */
    public Product pick(String title) {
        Category[] categories = Category.values();
        List<String> options = new ArrayList<>();
        for (Category category : categories) {
            options.add(category.getDisplayName());
        }
        options.add(ENTER_ID);
        options.add(BACK);

        int choice = menu.select(title + " - Choose a Category", options);
        if (choice == categories.length) {
            io.printHeader(title + " - Product ID", "For example VEG001. Type # to go back.");
            return io.readValid("Product ID: ", productService::findById);
        }
        if (choice == categories.length + 1) {
            throw new ActionCancelledException();
        }
        return pickFromCategory(title, categories[choice]);
    }

    private Product pickFromCategory(String title, Category category) {
        List<Product> products = productService.getByCategory(category);
        List<String> options = new ArrayList<>();
        products.forEach(product -> options.add(TableFormatter.productOption(product)));
        options.add(BACK);

        int choice = menu.select(title + " - " + category.getDisplayName(), options);
        if (choice == products.size()) {
            throw new ActionCancelledException();
        }
        return products.get(choice);
    }
}
