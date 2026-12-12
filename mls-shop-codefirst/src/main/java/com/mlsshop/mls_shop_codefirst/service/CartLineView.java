package com.mlsshop.mls_shop_codefirst.service;

import java.math.BigDecimal;

/** One line of the cart, as shown to the customer. */
public record CartLineView(
        Integer variantId,
        Integer productId,
        String productName,
        String size,
        String color,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal lineTotal) {
}