package com.mlsshop.mls_shop_codefirst.api;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Body of PUT /api/users/{userId}/cart/items/{variantId}. */
public record UpdateQuantityRequest(
        @NotNull(message = "The quantity is required")
        @Min(value = 1, message = "The quantity must be at least 1") Integer quantity) {
}