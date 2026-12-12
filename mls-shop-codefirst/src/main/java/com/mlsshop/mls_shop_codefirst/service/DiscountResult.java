package com.mlsshop.mls_shop_codefirst.service;

import com.mlsshop.mls_shop_codefirst.entity.Discount;

import java.math.BigDecimal;

/** The discount chosen for a cart, and the amount it takes off. */
public record DiscountResult(Discount discount, BigDecimal amount) {

    public static DiscountResult none() {
        return new DiscountResult(null, BigDecimal.ZERO);
    }

    public boolean isPresent() {
        return discount != null;
    }
}