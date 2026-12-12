package com.mlsshop.mls_shop_codefirst.api;

import com.github.benmanes.caffeine.cache.stats.CacheStats;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Control of the caches: statistics and clearing. (No authentication yet: for the demonstration.) */
@RestController
@RequestMapping("/api/admin/cache")
public class CacheAdminApiController {

    private final CacheManager cacheManager;

    public CacheAdminApiController(CacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }

    /** GET : entries, hits and misses of each cache. */
    @GetMapping
    public List<CacheStatsDto> stats() {
        return cacheManager.getCacheNames().stream().sorted().map(name -> {
            CaffeineCache cache = (CaffeineCache) cacheManager.getCache(name);
            com.github.benmanes.caffeine.cache.Cache<Object, Object> nativeCache = cache.getNativeCache();
            CacheStats stats = nativeCache.stats();
            return new CacheStatsDto(name, nativeCache.estimatedSize(), stats.hitCount(), stats.missCount(),
                    Math.round(stats.hitRate() * 1000) / 10.0);
        }).toList();
    }

    /** DELETE : empties all the caches (the equivalent of Clear() of the assignment). */
    @DeleteMapping
    public ResponseEntity<Void> clear() {
        for (String name : cacheManager.getCacheNames()) {
            Cache cache = cacheManager.getCache(name);
            if (cache != null) {
                cache.clear();
            }
        }
        return ResponseEntity.noContent().build();   // 204
    }
}