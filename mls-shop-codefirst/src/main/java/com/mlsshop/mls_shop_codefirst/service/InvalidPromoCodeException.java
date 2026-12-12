package com.mlsshop.mls_shop_codefirst.service;

/** Thrown when a promo code typed by the customer cannot be used. The message tells why. */
public class InvalidPromoCodeException extends BusinessRuleException {

    public InvalidPromoCodeException(String message) {
        super(message);
    }
}