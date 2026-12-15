package com.mlsshop.mls_shop_worker;

import java.math.BigDecimal;
import java.util.UUID;

/** The command received from the API (same fields as in the API: this is the JSON contract). */
public record SendOrderConfirmationEmail(
        UUID messageId,
        Integer orderId,
        String email,
        String firstName,
        BigDecimal total) {
}