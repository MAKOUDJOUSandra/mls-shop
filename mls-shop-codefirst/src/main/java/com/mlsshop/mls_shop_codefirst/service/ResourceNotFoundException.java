package com.mlsshop.mls_shop_codefirst.service;

/** The requested user, product variant or cart line does not exist. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}