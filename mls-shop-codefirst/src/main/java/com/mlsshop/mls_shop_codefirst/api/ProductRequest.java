package com.mlsshop.mls_shop_codefirst.api;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Model received by the API (body of the POST request): what a client can send. */
public record ProductRequest(

        @NotBlank(message = "The name is required")
        @Size(max = 150, message = "The name must have at most 150 characters")
        String name,

        @Size(max = 100, message = "The brand must have at most 100 characters")
        String brand,

        @Size(max = 30, message = "The reference must have at most 30 characters")
        String sku,

        @Size(max = 100, message = "The material must have at most 100 characters")
        String material,

        @NotNull(message = "The price is required")
        @DecimalMin(value = "0.00", message = "The price cannot be negative")
        @Digits(integer = 8, fraction = 2, message = "The price must have at most 2 decimals")
        BigDecimal price,

        @NotNull(message = "Please choose a category")
        Integer categoryId,

        // Boolean (not boolean): a client may leave it out, and then the product is visible
        Boolean active) {
}