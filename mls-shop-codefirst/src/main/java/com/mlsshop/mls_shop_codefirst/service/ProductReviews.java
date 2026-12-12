package com.mlsshop.mls_shop_codefirst.service;

import com.mlsshop.mls_shop_codefirst.entity.Review;

import java.util.List;

/** The reviews of a product and their average rating (null when there is no review). */
public record ProductReviews(Double average, List<Review> reviews) {
}