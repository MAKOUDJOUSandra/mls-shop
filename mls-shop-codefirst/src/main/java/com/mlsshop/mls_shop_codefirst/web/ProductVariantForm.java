package com.mlsshop.mls_shop_codefirst.web;

import com.mlsshop.mls_shop_codefirst.entity.ProductVariant;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * View model of a product variant: fields of two tables (product and product_variant).
 * Equivalent of the CarViewModel of the laboratory.
 */
public class ProductVariantForm {

    private Integer id;

    // Foreign key chosen in the selection list of the form
    @NotNull(message = "Please choose a product")
    private Integer productId;

    // Field of the other table, only used to display the name of the product
    private String productName;

    @NotBlank(message = "The size is required")
    @Size(max = 10, message = "The size must have at most 10 characters")
    private String size;

    @NotBlank(message = "The color is required")
    @Size(max = 50, message = "The color must have at most 50 characters")
    private String color;

    @NotNull(message = "The stock is required")
    @Min(value = 0, message = "The stock cannot be negative")
    @Max(value = 1000000, message = "The stock cannot be greater than 1,000,000")
    private Integer stock = 0;

    /** Builds the view model from an entity (its product must already be loaded). */
    public static ProductVariantForm fromEntity(ProductVariant v) {
        ProductVariantForm form = new ProductVariantForm();
        form.setId(v.getId());
        form.setProductId(v.getProduct().getId());
        form.setProductName(v.getProduct().getName());
        form.setSize(v.getSize());
        form.setColor(v.getColor());
        form.setStock(v.getStock());
        return form;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }
}