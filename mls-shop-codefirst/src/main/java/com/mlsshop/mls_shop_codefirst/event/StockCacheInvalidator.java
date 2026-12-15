package com.mlsshop.mls_shop_codefirst.event;

import com.mlsshop.mls_shop_codefirst.cache.CacheNames;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Consumer 3: after an order, the availability of the variants may have changed (stock),
 * so the cache of the variants is emptied. OrderServiceImpl does not know this class.
 */
@Component
public class StockCacheInvalidator {

    private static final Logger log = LoggerFactory.getLogger(StockCacheInvalidator.class);

    private final CacheManager cacheManager;

    public StockCacheInvalidator(CacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }

    @Order(1)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderPlaced(OrderPlacedEvent event) {
        try {
            Cache cache = cacheManager.getCache(CacheNames.VARIANTS);
            if (cache != null) {
                cache.clear();
            }
            log.info("Cache '{}' emptied after order {}: the availability of the variants may have changed",
                    CacheNames.VARIANTS, event.orderId());
        } catch (Exception e) {
            log.error("Emptying the cache after order {} failed: {}", event.orderId(), e.getMessage());
        }
    }
}