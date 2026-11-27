package com.freshmart.builder;

import com.freshmart.decorator.BaseBill;
import com.freshmart.exception.OrderValidationException;
import com.freshmart.model.Category;
import com.freshmart.model.Customer;
import com.freshmart.model.Order;
import com.freshmart.model.OrderItem;
import com.freshmart.model.OrderStatus;
import com.freshmart.model.Product;
import com.freshmart.model.TimeSlot;
import com.freshmart.state.OrderState;
import com.freshmart.state.PlacedState;
import com.freshmart.strategy.PricingStrategy;
import com.freshmart.strategy.PricingStrategyRegistry;
import com.freshmart.util.MoneyUtil;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * BUILDER PATTERN - builds an Order step by step.
 *
 *   Order order = new OrderBuilder(1001)
 *           .customer(customer)
 *           .addItem(carrot, 5)
 *           .deliveryDate(tomorrow)
 *           .timeSlot(TimeSlot.MORNING)
 *           .initialState(new PlacedState())   // optional, Placed is the default
 *           .build();
 *
 * build() checks every order rule and throws OrderValidationException with a
 * clear reason if any rule fails. Stock is NOT changed here; OrderService
 * reduces stock only after build() succeeds.
 */
public class OrderBuilder {

    private final int orderId;
    private Customer customer;
    // ArrayList: items in the order the customer added them.
    private final List<OrderItem> items = new ArrayList<>();
    private LocalDate deliveryDate;
    private TimeSlot timeSlot;
    private OrderState initialState = new PlacedState();

    public OrderBuilder(int orderId) {
        this.orderId = orderId;
    }

    public OrderBuilder customer(Customer customer) {
        this.customer = customer;
        return this;
    }

    /** Adds a product. Adding the same product again adds to its quantity. */
    public OrderBuilder addItem(Product product, int quantity) {
        if (product == null) {
            throw new OrderValidationException("Product is required.");
        }
        if (quantity <= 0) {
            throw new OrderValidationException("Quantity for " + product.getName() + " must be at least 1.");
        }
        for (int i = 0; i < items.size(); i++) {
            OrderItem existing = items.get(i);
            if (existing.getProductId().equals(product.getProductId())) {
                items.set(i, new OrderItem(product, existing.getQuantity() + quantity));
                return this;
            }
        }
        items.add(new OrderItem(product, quantity));
        return this;
    }

    public OrderBuilder deliveryDate(LocalDate deliveryDate) {
        this.deliveryDate = deliveryDate;
        return this;
    }

    public OrderBuilder timeSlot(TimeSlot timeSlot) {
        this.timeSlot = timeSlot;
        return this;
    }

    public OrderBuilder initialState(OrderState initialState) {
        this.initialState = initialState;
        return this;
    }

    /** Checks every rule, then creates the order. */
    public Order build() {
        validateCustomer();
        validateItemsPresent();                 // Rule 2
        validateStock();                        // Rule 1, Assumptions 2 and 3
        validateDeliverySchedule();             // Rules 3 and 4
        validateCategoryMinimums();             // Assumption 8
        validateInitialState();
        return new Order(orderId, customer, items, deliveryDate, timeSlot, initialState);
    }

    private void validateCustomer() {
        if (customer == null) {
            throw new OrderValidationException("A customer is required.");
        }
    }

    private void validateItemsPresent() {
        if (items.isEmpty()) {
            throw new OrderValidationException("An order must have at least one product.");
        }
    }

    private void validateStock() {
        for (OrderItem item : items) {
            Product product = item.getProduct();
            if (!product.getStockStatus().isOrderable()) {
                throw new OrderValidationException(product.getName() + " (" + product.getProductId() + ") is "
                        + product.getStockStatus() + ". Only In Stock products can be ordered.");
            }
            if (item.getQuantity() > product.getStockQuantity()) {
                throw new OrderValidationException("Requested quantity " + item.getQuantity() + " for "
                        + product.getName() + " is more than the available stock of " + product.getStockQuantity() + ".");
            }
        }
    }

    private void validateDeliverySchedule() {
        if (deliveryDate == null) {
            throw new OrderValidationException("A delivery date is required.");
        }
        if (timeSlot == null) {
            throw new OrderValidationException("A delivery time slot is required.");
        }
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        if (deliveryDate.isBefore(tomorrow)) {
            throw new OrderValidationException("Same-day or past delivery is not allowed. Choose "
                    + tomorrow + " or a later date.");
        }
    }

    /** Each category subtotal must reach that category's minimum order value. */
    private void validateCategoryMinimums() {
        for (Map.Entry<Category, BigDecimal> entry : new BaseBill(items).getCategoryAmounts().entrySet()) {
            PricingStrategy strategy = PricingStrategyRegistry.forCategory(entry.getKey());
            if (entry.getValue().compareTo(strategy.getMinimumOrderValue()) < 0) {
                throw new OrderValidationException(entry.getKey() + " subtotal LKR " + MoneyUtil.format(entry.getValue())
                        + " is below the minimum order value of LKR "
                        + MoneyUtil.format(strategy.getMinimumOrderValue()) + " for " + entry.getKey() + ".");
            }
        }
    }

    private void validateInitialState() {
        if (initialState == null || initialState.getStatus() != OrderStatus.PLACED) {
            throw new OrderValidationException("A new order must start in the Placed status.");
        }
    }
}
