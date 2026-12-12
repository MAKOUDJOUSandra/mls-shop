package com.mlsshop.mls_shop_codefirst.web;

import com.mlsshop.mls_shop_codefirst.entity.Product;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * View model of a product: the data shown in (and typed into) the web pages.
 * The validation rules of the forms are declared here.
 */
public class ProductForm {

    private Integer id;

    @NotBlank(message = "The name is required")
    @Size(max = 150, message = "The name must have at most 150 characters")
    private String name;

    @Size(max = 100, message = "The brand must have at most 100 characters")
    private String brand;

    @Size(max = 30, message = "The reference must have at most 30 characters")
    private String sku;

    @Size(max = 100, message = "The material must have at most 100 characters")
    private String material;

    @NotNull(message = "The price is required")
    @DecimalMin(value = "0.00", message = "The price cannot be negative")
    @Digits(integer = 8, fraction = 2, message = "The price must have at most 2 decimals")
    private BigDecimal price;

    @NotNull(message = "Please choose a category")
    private Integer categoryId;

    private boolean active = true;

    // Only used to display the name of the category (Index and Details pages)
    private String categoryName;

    /** Builds the view model from an entity (its category must already be loaded). */
    public static ProductForm fromEntity(Product p) {
        ProductForm form = new ProductForm();
        form.setId(p.getId());
        form.setName(p.getName());
        form.setBrand(p.getBrand());
        form.setSku(p.getSku());
        form.setMaterial(p.getMaterial());
        form.setPrice(p.getPrice());
        form.setCategoryId(p.getCategory().getId());
        form.setCategoryName(p.getCategory().getName());
        form.setActive(p.getActive() != null && p.getActive());
        return form;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
}