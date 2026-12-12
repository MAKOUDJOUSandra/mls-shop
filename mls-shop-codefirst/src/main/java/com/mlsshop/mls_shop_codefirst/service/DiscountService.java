package com.mlsshop.mls_shop_codefirst.service;

import java.util.List;

/** Business rules of the discounts: which discount applies to a cart? */
public interface DiscountService {

    /**
     * Finds the best discount for a cart: the rule that takes the largest amount off.
     * The automatic rules and the rule of the promo code (if any) are compared.
     *
     * @param promoCode the code typed by the customer, or null
     * @throws InvalidPromoCodeException if the code is unknown, expired, already used... or useless for this cart
     */
    DiscountResult findBestDiscount(Integer userId, List<PricedLine> lines, String promoCode);
}