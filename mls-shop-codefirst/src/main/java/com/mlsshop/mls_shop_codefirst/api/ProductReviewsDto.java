package com.mlsshop.mls_shop_codefirst.api;

import java.util.List;

/** The reviews of a product with their count and average (averageRating is null without review). */
public record ProductReviewsDto(Double averageRating, int reviewCount, List<ProductReviewDto> reviews) {
}