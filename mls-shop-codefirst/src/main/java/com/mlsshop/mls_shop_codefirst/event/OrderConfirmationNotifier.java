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

import java.util.Locale;

/** Consumer 1: records a confirmation message for the customer (simulation of an e-mail). */
@Component
public class OrderConfirmationNotifier {

    private static final Logger log = LoggerFactory.getLogger(OrderConfirmationNotifier.class);

    private final JdbcTemplate jdbc;
    private final boolean simulateFailure;

    public OrderConfirmationNotifier(JdbcTemplate jdbc,
                                     @Value("${app.events.simulate-notification-failure:false}") boolean simulateFailure) {
        this.jdbc = jdbc;
        this.simulateFailure = simulateFailure;
    }

    @Order(2)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onOrderPlaced(OrderPlacedEvent event) {
        try {
            if (simulateFailure) {
                throw new IllegalStateException("Simulated failure of the notification service");
            }
            String message = String.format(Locale.ROOT,
                    "Hello %s, your order n° %d is confirmed: %d item(s), total %.2f.",
                    event.userFirstName(), event.orderId(), event.itemCount(), event.total());
            jdbc.update("INSERT INTO notification (user_id, order_id, type, message) VALUES (?, ?, ?, ?)",
                    event.userId(), event.orderId(), "ORDER_CONFIRMATION", message);
            log.info("Confirmation sent to user {} for order {}", event.userId(), event.orderId());        } catch (Exception e) {
            // A failing consumer must not break the order (already confirmed) nor the other consumers
            log.error("Confirmation of order {} failed: {}", event.orderId(), e.getMessage());
        }
    }
}