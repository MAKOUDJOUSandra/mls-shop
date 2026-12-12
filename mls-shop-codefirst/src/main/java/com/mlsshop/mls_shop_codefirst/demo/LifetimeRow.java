package com.mlsshop.mls_shop_codefirst.demo;

import java.time.LocalDateTime;

/** One line of the report: who used the probe, which instance it got, and its call counter. */
public record LifetimeRow(String user, String instanceId, int calls, LocalDateTime createdAt) {
}