package com.mlsshop.mls_shop_codefirst.service;

/** A business rule is not respected (for example: not enough stock). The message tells why. */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}