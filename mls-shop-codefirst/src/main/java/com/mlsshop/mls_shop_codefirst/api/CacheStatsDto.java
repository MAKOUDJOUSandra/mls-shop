package com.mlsshop.mls_shop_codefirst.api;

/** The state of one cache. */
public record CacheStatsDto(String name, long entries, long hits, long misses, double hitRatePercent) {
}