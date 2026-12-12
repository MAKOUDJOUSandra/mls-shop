package com.mlsshop.mls_shop_codefirst.api;

import com.mlsshop.mls_shop_codefirst.service.ProductReviews;
import com.mlsshop.mls_shop_codefirst.service.ReviewService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST API of the reviews shown on the page of a product. */
@RestController
@RequestMapping("/api/products/{productId}/reviews")
public class ProductReviewsApiController {

    private final ReviewService reviewService;
    private final ReviewMapper reviewMapper;

    public ProductReviewsApiController(ReviewService reviewService, ReviewMapper reviewMapper) {
        this.reviewService = reviewService;
        this.reviewMapper = reviewMapper;
    }

    /** GET : the reviews of a visible product (404 for a hidden or unknown product). */
    @GetMapping
    public ProductReviewsDto getReviews(@PathVariable Integer productId) {
        ProductReviews result = reviewService.getReviewsOfProduct(productId);
        return new ProductReviewsDto(result.average(), result.reviews().size(),
                reviewMapper.toProductReviewDtoList(result.reviews()));
    }
}