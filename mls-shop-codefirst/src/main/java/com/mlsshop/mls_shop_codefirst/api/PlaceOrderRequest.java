package com.mlsshop.mls_shop_codefirst.api;

/** Body of POST /api/users/{userId}/orders (the whole body is optional). */
public record PlaceOrderRequest(String promoCode) {
}