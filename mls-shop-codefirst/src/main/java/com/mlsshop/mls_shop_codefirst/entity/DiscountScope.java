package com.mlsshop.mls_shop_codefirst.entity;

/** What a discount rule applies to. */
public enum DiscountScope {
    ORDER,      // the whole cart
    CATEGORY,   // the items of one category
    PRODUCT     // the items of one product
}