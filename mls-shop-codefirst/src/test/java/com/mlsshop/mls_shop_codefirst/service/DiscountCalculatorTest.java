package com.mlsshop.mls_shop_codefirst.service;

import com.mlsshop.mls_shop_codefirst.entity.Category;
import com.mlsshop.mls_shop_codefirst.entity.Discount;
import com.mlsshop.mls_shop_codefirst.entity.DiscountScope;
import com.mlsshop.mls_shop_codefirst.entity.Product;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DiscountCalculatorTest {

    // ---------- helpers ----------
    private static Discount rule(DiscountScope scope, String percent, int minQuantity, String minAmount) {
        Discount d = new Discount();
        d.setScope(scope);
        d.setDiscountPercent(new BigDecimal(percent));
        d.setMinQuantity(minQuantity);
        d.setMinOrderAmount(new BigDecimal(minAmount));
        return d;
    }

    private static Category category(int id) {
        Category c = new Category();
        c.setId(id);
        return c;
    }

    private static Product product(int id) {
        Product p = new Product();
        p.setId(id);
        return p;
    }

    private static PricedLine line(int productId, int categoryId, String price, int quantity) {
        return new PricedLine(productId, categoryId, new BigDecimal(price), quantity);
    }

    /** Compares the amounts whatever their scale (0 and 0.00 are the same amount). */
    private static void assertAmount(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual),
                "expected " + expected + " but was " + actual);
    }

    // ---------- tests ----------
    @Test
    void orderRule_takesThePercentageOfTheWholeCart() {
        Discount d = rule(DiscountScope.ORDER, "10", 1, "0");
        assertAmount("10.00", DiscountCalculator.amountFor(d, List.of(line(1, 1, "50.00", 2))));
    }

    @Test
    void orderRule_needsTheMinimumAmountOfTheCart() {
        Discount d = rule(DiscountScope.ORDER, "5", 1, "150");
        assertAmount("0", DiscountCalculator.amountFor(d, List.of(line(1, 1, "70.00", 2))));    // 140
        assertAmount("8.00", DiscountCalculator.amountFor(d, List.of(line(1, 1, "80.00", 2)))); // 160
    }

    @Test
    void categoryRule_needsTheMinimumQuantityOfThatCategory() {
        Discount d = rule(DiscountScope.CATEGORY, "15", 3, "0");
        d.setCategory(category(1));
        // 2 t-shirts (category 1) and 5 jeans (category 2): not enough t-shirts
        assertAmount("0", DiscountCalculator.amountFor(d,
                List.of(line(1, 1, "19.90", 2), line(3, 2, "59.90", 5))));
        // 3 t-shirts: 15% of 59.70 = 8.955, rounded to 8.96
        assertAmount("8.96", DiscountCalculator.amountFor(d, List.of(line(1, 1, "19.90", 3))));
    }

    @Test
    void productRule_appliesOnlyToTheLinesOfThatProduct() {
        Discount d = rule(DiscountScope.PRODUCT, "20", 1, "0");
        d.setProduct(product(9));
        // sneakers (product 9) 89.90 and 2 t-shirts: 20% of 89.90 = 17.98
        assertAmount("17.98", DiscountCalculator.amountFor(d,
                List.of(line(9, 5, "89.90", 1), line(1, 1, "19.90", 2))));
    }

    @Test
    void emptyCart_hasNoDiscount() {
        Discount d = rule(DiscountScope.ORDER, "10", 1, "0");
        assertAmount("0", DiscountCalculator.amountFor(d, List.of()));
    }

    @Test
    void productRule_withoutThatProductInTheCart_hasNoDiscount() {
        Discount d = rule(DiscountScope.PRODUCT, "20", 1, "0");
        d.setProduct(product(9));
        assertAmount("0", DiscountCalculator.amountFor(d, List.of(line(1, 1, "19.90", 3))));
    }
}