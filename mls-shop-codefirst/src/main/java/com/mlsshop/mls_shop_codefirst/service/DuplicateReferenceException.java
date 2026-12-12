package com.mlsshop.mls_shop_codefirst.service;

/** Thrown when a product reference (sku) is already used by another product. */
public class DuplicateReferenceException extends RuntimeException {

    public DuplicateReferenceException(String message) {
        super(message);
    }
}