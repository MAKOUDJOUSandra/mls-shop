package com.mlsshop.mls_shop_codefirst.messaging;

import com.mlsshop.mls_shop_codefirst.cache.CacheNames;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;

/**
 * Receives the events of ALL the instances (also its own) and empties the cache of the variants.
 * Emptying a cache is idempotent: receiving the same event twice does no harm.
 */
@Component
@ConditionalOnProperty(name = "app.messaging.enabled", havingValue = "true")
public class CacheInvalidationListener {

    private static final Logger log = LoggerFactory.getLogger(CacheInvalidationListener.class);

    private final CacheManager cacheManager;
    private final String instance;

    public CacheInvalidationListener(CacheManager cacheManager, @Value("${server.port}") String instance) {
        this.cacheManager = cacheManager;
        this.instance = instance;
    }

    // ackMode NONE = autoAck: the message is considered delivered as soon as it is sent (at-most-once).
    // Acceptable here: a lost message only means a cache that expires by itself after 60 minutes.
    @RabbitListener(queues = "#{orderEventsQueue.name}", ackMode = "NONE")
    public void onOrderPlaced(OrderPlacedMessage message) {
        Cache cache = cacheManager.getCache(CacheNames.VARIANTS);
        if (cache != null) {
            cache.clear();
        }
        log.info("[instance {}] event of order {} (sent by instance {}): cache '{}' emptied",
                instance, message.orderId(), message.sourceInstance(), CacheNames.VARIANTS);
    }
}