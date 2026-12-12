package com.mlsshop.mls_shop_codefirst.service;

import com.mlsshop.mls_shop_codefirst.cache.CacheNames;
import com.mlsshop.mls_shop_codefirst.entity.Review;
import com.mlsshop.mls_shop_codefirst.repository.ProductRepository;
import com.mlsshop.mls_shop_codefirst.repository.ReviewRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/** Accessor of the reviews: lists reviews and deletes them. */
@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private static final Logger log = LoggerFactory.getLogger(ReviewService.class);

    public ReviewService(ReviewRepository reviewRepository, ProductRepository productRepository) {
        this.reviewRepository = reviewRepository;
        this.productRepository = productRepository;
    }

    /** All the reviews, with their product and their author loaded. */
    @Transactional(readOnly = true)
    public List<Review> getReviews() {
        return reviewRepository.findAllWithDetails();
    }

    /** The reviews of a visible product, newest first, with their average rating (one decimal). */
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = CacheNames.REVIEWS, key = "#productId")
    public ProductReviews getReviewsOfProduct(Integer productId) {
        log.info("CACHE MISS: reviews of product {} loaded from the database", productId);
        productRepository.findById(productId)
                .filter(p -> Boolean.TRUE.equals(p.getActive()))
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        List<Review> reviews = reviewRepository.findDetailedByProductId(productId);
        Double average = reviews.isEmpty() ? null
                : Math.round(reviews.stream().mapToInt(Review::getRating).average().orElse(0) * 10) / 10.0;
        return new ProductReviews(average, reviews);
    }

    /**
     * Physical (hard) delete: the review is removed from the database.
     * No other table references a review, so no history is lost.
     * Returns false if the review does not exist.
     */
    @Transactional
    @CacheEvict(cacheNames = CacheNames.REVIEWS, allEntries = true)
    public boolean deleteReview(Integer id) {
        if (!reviewRepository.existsById(id)) {
            log.warn("Physical delete refused: review {} not found", id);
            return false;
        }
        reviewRepository.deleteById(id);
        log.info("Review {} deleted (physical delete)", id);
        return true;
    }
}