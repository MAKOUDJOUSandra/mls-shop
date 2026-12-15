package com.mlsshop.mls_shop_codefirst.messaging;

import com.mlsshop.mls_shop_codefirst.event.OrderPlacedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.UUID;

/** Consumer 5: forwards the in-process event to the other instances through the fanout exchange. */
@Component
@ConditionalOnProperty(name = "app.messaging.enabled", havingValue = "true")
public class OrderEventForwarder {

    private static final Logger log = LoggerFactory.getLogger(OrderEventForwarder.class);

    private final RabbitTemplate rabbitTemplate;
    private final String instance;

    public OrderEventForwarder(RabbitTemplate rabbitTemplate, @Value("${server.port}") String instance) {
        this.rabbitTemplate = rabbitTemplate;
        this.instance = instance;
    }
    @Order(0)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderPlaced(OrderPlacedEvent event) {
        try {
            OrderPlacedMessage message = new OrderPlacedMessage(UUID.randomUUID(), event.orderId(),
                    event.lines().stream().map(OrderPlacedEvent.Line::variantId).distinct().toList(), instance);
            // A fanout exchange ignores the routing key: "" is enough
            rabbitTemplate.convertAndSend(MessagingNames.ORDER_EVENTS_EXCHANGE, "", message);
            log.info("Event of order {} sent to exchange '{}' (instance {})",
                    event.orderId(), MessagingNames.ORDER_EVENTS_EXCHANGE, instance);
        } catch (Exception e) {
            log.error("Sending the event of order {} to the other instances failed: {}",
                    event.orderId(), e.getMessage());
        }
    }
}