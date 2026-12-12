package com.mlsshop.mls_shop_codefirst.api;

import com.mlsshop.mls_shop_codefirst.entity.ProductVariant;

/** A variant of a product, as shown to the customer: available or not, never the stock itself. */
public record VariantDto(Integer id, String size, String color, boolean inStock) {

    public static VariantDto fromEntity(ProductVariant v) {
        return new VariantDto(v.getId(), v.getSize(), v.getColor(), v.getStock() > 0);
    }
}