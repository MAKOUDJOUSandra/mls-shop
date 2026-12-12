package com.mlsshop.mls_shop_codefirst.api;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Body of POST /api/users/{userId}/cart/items. */
public record AddCartItemRequest(
        @NotNull(message = "The variant is required") Integer variantId,
        @NotNull(message = "The quantity is required")
        @Min(value = 1, message = "The quantity must be at least 1") Integer quantity) {
}