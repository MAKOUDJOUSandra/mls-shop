package com.mlsshop.mls_shop_codefirst.cache;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

/** Turns on the cache annotations (@Cacheable, @CacheEvict). The caches are described in application.properties. */
@Configuration
@EnableCaching(order = 0)
public class CacheConfig {
}