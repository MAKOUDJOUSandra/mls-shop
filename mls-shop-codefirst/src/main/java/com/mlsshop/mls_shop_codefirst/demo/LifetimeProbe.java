package com.mlsshop.mls_shop_codefirst.demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.UUID;

/** A probe that shows how long an injected object lives: it has an id, a creation time and a call counter. */
public class LifetimeProbe {

    private static final Logger log = LoggerFactory.getLogger(LifetimeProbe.class);

    private final String scopeName;
    private final String id = UUID.randomUUID().toString().substring(0, 8);
    private final LocalDateTime createdAt = LocalDateTime.now();
    private int calls;

    public LifetimeProbe(String scopeName) {
        this.scopeName = scopeName;
        log.info("NEW instance of the probe: id={} scope={}", id, scopeName);
    }

    public String getId() {
        return id;
    }

    public String getScopeName() {
        return scopeName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** Counts a use of the probe and returns the new count. */
    public synchronized int touch() {
        calls++;
        return calls;
    }
}