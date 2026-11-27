package com.freshmart.service;

import com.freshmart.exception.EntityNotFoundException;
import com.freshmart.model.Category;
import com.freshmart.model.Product;
import com.freshmart.model.StockStatus;
import com.freshmart.util.InputValidator;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Product catalogue and inventory (admin features + customer browse/search).
 */
public class ProductService {

    private static final int ID_DIGITS = 3;

    // HashMap keyed by Product ID: find, update and remove are O(1) on average.
    private final Map<String, Product> products = new HashMap<>();
    // EnumMap: the last ID number used in each category. It only ever goes up,
    // so the ID of a removed product is never given to a new product.
    private final Map<Category, Integer> lastIdNumbers = new EnumMap<>(Category.class);

    /**
     * Adds a product with an automatically generated primary key:
     * category prefix + next number, for example VEG001, VEG002, DAI001.
     */
    public Product addProduct(String name, Category category, BigDecimal unitPrice, int stockQuantity) {
        String productId = nextProductId(category);
        Product product = new Product(productId, name, category, unitPrice, stockQuantity);  // validates first
        lastIdNumbers.merge(category, 1, Integer::sum);       // only used up once the product is valid
        products.put(productId, product);
        return product;
    }

    /** The ID the next product in this category will get (shown to the admin before saving). */
    public String nextProductId(Category category) {
        int next = lastIdNumbers.getOrDefault(category, 0) + 1;
        return category.getIdPrefix() + String.format("%0" + ID_DIGITS + "d", next);
    }

    public void updateProduct(String productId, String name, Category category, BigDecimal unitPrice) {
        // Check every value first so a bad value never leaves the product half updated.
        InputValidator.requireText(name, "Product name");
        InputValidator.requirePositiveAmount(unitPrice, "Unit price");
        Product product = findById(productId);
        product.setName(name);
        product.setCategory(category);
        product.setUnitPrice(unitPrice);
    }

    public Product removeProduct(String productId) {
        Product removed = products.remove(normaliseId(productId));
        if (removed == null) {
            throw new EntityNotFoundException("No product found with ID " + productId + ".");
        }
        return removed;
    }

    public void updateStockQuantity(String productId, int stockQuantity) {
        findById(productId).setStockQuantity(stockQuantity);
    }

    public void updateStockStatus(String productId, StockStatus stockStatus) {
        findById(productId).setStockStatus(stockStatus);
    }

    public Product findById(String productId) {
        Product product = products.get(normaliseId(productId));
        if (product == null) {
            throw new EntityNotFoundException("No product found with ID " + productId + ".");
        }
        return product;
    }

    /** Partial, case-insensitive name search. */
    public List<Product> searchByName(String text) {
        String needle = InputValidator.requireText(text, "Search text").toLowerCase();
        return products.values().stream()
                .filter(product -> product.getName().toLowerCase().contains(needle))
                .sorted(Comparator.comparing(Product::getProductId))
                .toList();
    }

    /** Products that cannot be ordered right now (Low Stock or Out of Stock). */
    public List<Product> getStockAlerts() {
        return products.values().stream()
                .filter(product -> !product.getStockStatus().isOrderable())
                .sorted(Comparator.comparing(Product::getProductId))
                .toList();
    }

    public List<Product> getByCategory(Category category) {
        return products.values().stream()
                .filter(product -> product.getCategory() == category)
                .sorted(Comparator.comparing(Product::getProductId))
                .toList();
    }

    private static String normaliseId(String productId) {
        return InputValidator.requireText(productId, "Product ID").toUpperCase();
    }
}
