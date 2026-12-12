package com.mlsshop.mls_shop_codefirst.service;

import com.mlsshop.mls_shop_codefirst.entity.Discount;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Pure calculation of the amount taken off by ONE discount rule on a cart.
 * No database, no Spring: easy to test.
 */
public final class DiscountCalculator {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private DiscountCalculator() {
    }

    /** Total of the lines, before any discount. */
    public static BigDecimal subtotal(List<PricedLine> lines) {
        return lines.stream()
                .map(PricedLine::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** The amount the rule takes off the cart (zero when its conditions are not met). */
    public static BigDecimal amountFor(Discount discount, List<PricedLine> lines) {
        // Condition 1: minimum amount of the whole cart
        if (subtotal(lines).compareTo(discount.getMinOrderAmount()) < 0) {
            return BigDecimal.ZERO;
        }

        // The lines the rule applies to, according to its scope
        List<PricedLine> eligible = lines.stream()
                .filter(line -> appliesTo(discount, line))
                .toList();

        // Condition 2: minimum quantity of the concerned items
        int quantity = eligible.stream().mapToInt(PricedLine::quantity).sum();
        if (quantity == 0 || quantity < discount.getMinQuantity()) {
            return BigDecimal.ZERO;
        }

        // The percentage applies to the concerned lines only, rounded to the cent
        return subtotal(eligible)
                .multiply(discount.getDiscountPercent())
                .divide(HUNDRED, 2, RoundingMode.HALF_UP);
    }

    private static boolean appliesTo(Discount discount, PricedLine line) {
        return switch (discount.getScope()) {
            case ORDER -> true;
            case CATEGORY -> discount.getCategory() != null
                    && discount.getCategory().getId().equals(line.categoryId());
            case PRODUCT -> discount.getProduct() != null
                    && discount.getProduct().getId().equals(line.productId());
        };
    }
}