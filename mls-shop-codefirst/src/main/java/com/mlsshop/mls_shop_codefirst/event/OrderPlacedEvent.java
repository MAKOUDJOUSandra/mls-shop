package com.mlsshop.mls_shop_codefirst.event;

import java.math.BigDecimal;
import java.util.List;

/**
 * Event published when an order has been placed.
 * It carries a copy of the data (no entity): the consumers run after the transaction, outside the session.
 */
public record OrderPlacedEvent(
        Integer orderId,
        Integer userId,
        String userFirstName,
        String userEmail,
        BigDecimal total,
        List<Line> lines) {

    /** One ordered line. */
    public record Line(Integer variantId, String productName, String size, String color, int quantity) {
    }

    public int itemCount() {
        return lines.stream().mapToInt(Line::quantity).sum();
    }
}