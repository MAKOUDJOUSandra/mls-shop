package com.mlsshop.mls_shop_codefirst.service;

import com.mlsshop.mls_shop_codefirst.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** An order, as shown to the customer. */
public record OrderSummary(
        Integer orderId,
        Integer userId,
        LocalDateTime orderDate,
        OrderStatus status,
        List<OrderLineView> lines,
        int itemCount,
        BigDecimal subtotal,
        String discountName,       // null when no discount was applied
        String discountCode,       // null for an automatic discount
        BigDecimal discountAmount,
        BigDecimal total) {
}