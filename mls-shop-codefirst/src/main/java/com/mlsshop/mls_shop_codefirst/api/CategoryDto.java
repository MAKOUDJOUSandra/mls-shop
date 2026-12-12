package com.mlsshop.mls_shop_codefirst.api;

/** Model returned by the API for a category. */
public record CategoryDto(Integer id, String name, String description) {
}