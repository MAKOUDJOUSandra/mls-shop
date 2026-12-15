package com.mlsshop.mls_shop_codefirst.messaging;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Command (imperative name): "send the confirmation e-mail of this order".
 * It carries everything the Worker needs, because the Worker does not read the database.
 * messageId lets a consumer detect a message received twice (idempotence).
 */
public record SendOrderConfirmationEmail(
        UUID messageId,
        Integer orderId,
        String email,
        String firstName,
        BigDecimal total) {
}