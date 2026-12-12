package com.mlsshop.mls_shop_codefirst.service;

import java.math.BigDecimal;
import java.util.List;

/** The cart as shown to the customer: lines, subtotal, best discount and total. */
public record CartSummary(
        Integer userId,
        List<CartLineView> lines,
        int itemCount,
        BigDecimal subtotal,
        String discountName,       // null when no discount applies
        String discountCode,       // null for an automatic discount
        BigDecimal discountAmount,
        BigDecimal total) {
}