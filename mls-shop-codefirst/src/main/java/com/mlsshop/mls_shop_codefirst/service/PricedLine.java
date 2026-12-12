package com.mlsshop.mls_shop_codefirst.service;

import java.math.BigDecimal;

/** A line of a cart, reduced to what the discount calculation needs. */
public record PricedLine(Integer productId, Integer categoryId, BigDecimal unitPrice, int quantity) {

    public BigDecimal lineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}