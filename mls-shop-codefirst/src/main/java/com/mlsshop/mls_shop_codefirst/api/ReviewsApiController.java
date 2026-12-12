package com.mlsshop.mls_shop_codefirst.api;

import com.mlsshop.mls_shop_codefirst.service.ReviewService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/** REST API of the reviews: list and physical delete. */
@RestController
@RequestMapping("/api/reviews")
public class ReviewsApiController {

    private final ReviewService reviewService;
    private final ReviewMapper reviewMapper;

    public ReviewsApiController(ReviewService reviewService, ReviewMapper reviewMapper) {
        this.reviewService = reviewService;
        this.reviewMapper = reviewMapper;
    }

    /** GET /api/reviews : all the reviews. */
    @GetMapping
    public List<ReviewDto> getAll() {
        return reviewMapper.toDtoList(reviewService.getReviews());
    }

    /** DELETE /api/reviews/{id} : physical delete (204), or 404 if the review does not exist. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        if (!reviewService.deleteReview(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found");
        }
        return ResponseEntity.noContent().build();   // 204 No Content
    }
}