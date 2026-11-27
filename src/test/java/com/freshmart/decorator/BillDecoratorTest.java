package com.freshmart.decorator;

import com.freshmart.model.Category;
import com.freshmart.model.OrderItem;
import com.freshmart.model.Product;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Checks the decorator chain and the bill steps in the brief's exact order. */
class BillDecoratorTest {

    private static BigDecimal money(String value) {
        return new BigDecimal(value).setScale(2);
    }

    private static OrderItem item(String id, Category category, String unitPrice, int quantity) {
        return new OrderItem(new Product(id, "Item " + id, category, new BigDecimal(unitPrice), 100), quantity);
    }

    /** Summary lines only, in order: product total, discount, delivery fee, tax. */
    private static List<BigDecimal> summaryAmounts(Bill bill) {
        return bill.getBreakdown().stream()
                .filter(line -> !line.isDetail())
                .map(BillLine::getAmount)
                .toList();
    }

    @Test
    void briefExampleVegetables6000AndDairy5000Gives11653() {
        Bill bill = BillFactory.createBill(List.of(
                item("V1", Category.VEGETABLES, "600", 10),   // 6,000
                item("D1", Category.DAIRY, "500", 10)));      // 5,000

        assertEquals(List.of(money("11000"), money("-700"), money("700"), money("653")), summaryAmounts(bill));
        assertEquals(money("11653"), bill.getTotal());
    }

    @Test
    void noDiscountWhenOrderIsNotOver10000() {
        Bill bill = BillFactory.createBill(List.of(
                item("V1", Category.VEGETABLES, "300", 10),   // 3,000
                item("D1", Category.DAIRY, "400", 10)));      // 4,000
        // fee 300 + 400 = 700; tax 150 + 320 = 470
        assertEquals(List.of(money("7000"), money("0"), money("700"), money("470")), summaryAmounts(bill));
        assertEquals(money("8170"), bill.getTotal());
    }

    @Test
    void exactly10000IsNotDiscounted() {
        Bill bill = BillFactory.createBill(List.of(item("H1", Category.HOUSEHOLD_ESSENTIALS, "1000", 10)));
        // fee 500; tax 10% of 10,000 = 1,000
        assertEquals(money("0"), summaryAmounts(bill).get(1));
        assertEquals(money("11500"), bill.getTotal());
    }

    @Test
    void deliveryFeeIsChargedOncePerCategory() {
        Bill bill = BillFactory.createBill(List.of(
                item("F1", Category.FRUITS, "1000", 2),
                item("F2", Category.FRUITS, "500", 2)));      // two fruit items, one category
        assertEquals(money("350"), summaryAmounts(bill).get(2));
    }

    @Test
    void breakdownShowsEachLayerInOrder() {
        Bill bill = BillFactory.createBill(List.of(
                item("V1", Category.VEGETABLES, "600", 10),
                item("D1", Category.DAIRY, "500", 10)));
        List<String> labels = bill.getBreakdown().stream()
                .filter(line -> !line.isDetail())
                .map(BillLine::getLabel)
                .toList();
        assertEquals(List.of("Product total", "Discount", "Delivery fee", "Tax"), labels);
    }
}
