package com.mlsshop.mls_shop_codefirst.api;

import java.time.LocalDateTime;

/** Model returned by the API for a review: plain values, with the name of the product and of the author. */
public record ReviewDto(
        Integer id,
        Integer productId,
        String productName,
        String authorFirstName,
        Integer rating,
        String content,
        LocalDateTime createdAt) {
}