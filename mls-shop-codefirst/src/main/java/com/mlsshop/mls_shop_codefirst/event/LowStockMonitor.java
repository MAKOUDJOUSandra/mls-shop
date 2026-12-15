package com.mlsshop.mls_shop_codefirst.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** Consumer 2: records an alert when the stock of an ordered variant is low. */
@Component
public class LowStockMonitor {

    private static final Logger log = LoggerFactory.getLogger(LowStockMonitor.class);

    private final JdbcTemplate jdbc;
    private final int threshold;

    public LowStockMonitor(JdbcTemplate jdbc, @Value("${app.stock.alert-threshold:5}") int threshold) {
        this.jdbc = jdbc;
        this.threshold = threshold;
    }

    @Order(3)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onOrderPlaced(OrderPlacedEvent event) {
        try {
            for (OrderPlacedEvent.Line line : event.lines()) {
                Integer stock = jdbc.queryForObject(
                        "SELECT stock FROM product_variant WHERE id = ?", Integer.class, line.variantId());
                if (stock != null && stock <= threshold) {
                    jdbc.update("INSERT INTO stock_alert (variant_id, order_id, stock_left) VALUES (?, ?, ?)",
                            line.variantId(), event.orderId(), stock);
                    log.warn("LOW STOCK: {} ({}, {}) has only {} left after order {}",
                            line.productName(), line.size(), line.color(), stock, event.orderId());
                }
            }
        } catch (Exception e) {
            log.error("Stock check after order {} failed: {}", event.orderId(), e.getMessage());
        }
    }
}