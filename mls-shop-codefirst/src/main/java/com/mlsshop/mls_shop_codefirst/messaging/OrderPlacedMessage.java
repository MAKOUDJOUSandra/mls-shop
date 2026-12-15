package com.mlsshop.mls_shop_codefirst.messaging;

import java.util.List;
import java.util.UUID;

/** Event (past tense) sent to all the instances: thin version of OrderPlacedEvent (ids only). */
public record OrderPlacedMessage(
        UUID messageId,
        Integer orderId,
        List<Integer> variantIds,
        String sourceInstance) {
}