package com.mlsshop.mls_shop_codefirst.service;

import java.math.BigDecimal;

/** One line of an order, as shown to the customer (the price is the one of the purchase). */
public record OrderLineView(
        Integer variantId,
        String productName,
        String size,
        String color,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal lineTotal) {
}