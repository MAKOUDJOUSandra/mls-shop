package com.mlsshop.mls_shop_codefirst.api;

import java.time.LocalDateTime;

/** A review as shown on the page of a product: no e-mail, only the first name of the author. */
public record ProductReviewDto(Integer id, String authorFirstName, Integer rating, String content,
                               LocalDateTime createdAt) {
}