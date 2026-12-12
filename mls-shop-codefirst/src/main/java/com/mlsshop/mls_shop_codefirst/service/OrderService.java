package com.mlsshop.mls_shop_codefirst.service;

import java.util.List;

/** Business rules of the orders. */
public interface OrderService {

    /**
     * Turns the cart of a user into an order: checks the products and the stock, applies the best
     * discount (a promo code may be given, or null), decreases the stock, records the use of the
     * discount and empties the cart. Everything happens in ONE transaction: all or nothing.
     */
    OrderSummary placeOrder(Integer userId, String promoCode);

    /** The orders of a user, newest first. */
    List<OrderSummary> getOrders(Integer userId);
}