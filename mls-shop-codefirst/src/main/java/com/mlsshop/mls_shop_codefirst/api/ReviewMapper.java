package com.mlsshop.mls_shop_codefirst.api;

import com.mlsshop.mls_shop_codefirst.entity.Review;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ReviewMapper {

    @Mapping(source = "product.id", target = "productId")
    @Mapping(source = "product.name", target = "productName")
    @Mapping(source = "user.firstName", target = "authorFirstName")
    ReviewDto toDto(Review review);

    List<ReviewDto> toDtoList(List<Review> reviews);

    @Mapping(source = "user.firstName", target = "authorFirstName")
    ProductReviewDto toProductReviewDto(Review review);

    List<ProductReviewDto> toProductReviewDtoList(List<Review> reviews);
}