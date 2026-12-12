package com.mlsshop.mls_shop_codefirst.service;

/** Business rules of the cart. */
public interface CartService {

    /** The cart of a user, with the best discount (a promo code may be given, or null). */
    CartSummary getCart(Integer userId, String promoCode);

    /** Adds a quantity of a product variant (the quantities add up if the line already exists). */
    CartSummary addItem(Integer userId, Integer variantId, int quantity);

    /** Sets the quantity of a line that is already in the cart. */
    CartSummary updateQuantity(Integer userId, Integer variantId, int quantity);

    /** Removes a line from the cart. */
    CartSummary removeItem(Integer userId, Integer variantId);

    /** Empties the cart. */
    void clear(Integer userId);
}