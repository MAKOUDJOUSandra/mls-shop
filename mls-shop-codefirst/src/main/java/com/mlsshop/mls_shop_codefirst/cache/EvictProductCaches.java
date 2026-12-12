package com.mlsshop.mls_shop_codefirst.cache;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** To put on every method that creates, changes or hides a product: it empties the caches that depend on products. */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Caching(evict = {
        @CacheEvict(cacheNames = CacheNames.CATALOG, allEntries = true),
        @CacheEvict(cacheNames = CacheNames.PRODUCT, allEntries = true),
        @CacheEvict(cacheNames = CacheNames.VARIANTS, allEntries = true),
        @CacheEvict(cacheNames = CacheNames.REVIEWS, allEntries = true)
})
public @interface EvictProductCaches {
}