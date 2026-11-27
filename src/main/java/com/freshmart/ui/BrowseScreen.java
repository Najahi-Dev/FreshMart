package com.freshmart.ui;

import com.freshmart.model.Category;
import com.freshmart.model.Product;
import com.freshmart.service.ProductService;
import com.freshmart.util.InputValidator;

import java.util.ArrayList;
import java.util.List;

/**
 * Customer browsing: products by category, and search by name or Product ID.
 */
public class BrowseScreen extends Screen {

    private static final String STOCK_NOTE = "Only In Stock products can be ordered.";

    private final ProductService productService;

    public BrowseScreen(ConsoleIO io, MenuSelector menu, ProductService productService) {
        super(io, menu);
        this.productService = productService;
    }

    public void browseByCategory() {
        List<MenuOption> options = new ArrayList<>();
        for (Category category : Category.values()) {
            options.add(new MenuOption(category.getDisplayName(), "Products not shown", () -> showCategory(category)));
        }
        menuLoop(() -> "Browse Products - Choose a Category", () -> "", options, "Back");
    }

    public void search() {
        menuLoop(() -> "Search Products", () -> "", List.of(
                new MenuOption("Search by name (partial)", "Search failed", this::searchByName),
                new MenuOption("Search by Product ID", "Search failed", this::searchById)
        ), "Back");
    }

    private void showCategory(Category category) {
        io.printHeader("Browse Products - " + category.getDisplayName(), STOCK_NOTE);
        io.println(TableFormatter.productTable(productService.getByCategory(category)));
    }

    private void searchByName() {
        io.printHeader("Search Products - By Name", "Type part of a name, for example \"milk\". Type # to go back.");
        String text = io.readValid("Name contains: ", value -> InputValidator.requireText(value, "Search text"));
        List<Product> results = productService.searchByName(text);
        io.println("\n" + results.size() + " product(s) found for \"" + text + "\". " + STOCK_NOTE + "\n");
        io.println(TableFormatter.productTable(results));
    }

    private void searchById() {
        io.printHeader("Search Products - By Product ID", "For example VEG001. Type # to go back.");
        String productId = io.readValid("Product ID: ", value -> InputValidator.requireText(value, "Product ID"));
        io.println("");
        io.println(TableFormatter.productTable(List.of(productService.findById(productId))));
    }
}
