package com.mlsshop.mls_shop_codefirst.messaging;

import com.mlsshop.mls_shop_codefirst.event.OrderPlacedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.UUID;

/**
 * Consumer 4: turns the event "order placed" into the command "send the e-mail", put in a queue.
 * Only active with app.messaging.enabled=true.
 */
@Component
@ConditionalOnProperty(name = "app.messaging.enabled", havingValue = "true")
public class EmailCommandSender {

    private static final Logger log = LoggerFactory.getLogger(EmailCommandSender.class);

    private final RabbitTemplate rabbitTemplate;

    public EmailCommandSender(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Order(4)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderPlaced(OrderPlacedEvent event) {
        try {
            SendOrderConfirmationEmail command = new SendOrderConfirmationEmail(
                    UUID.randomUUID(), event.orderId(), event.userEmail(), event.userFirstName(), event.total());

            // Default exchange + queue name as routing key = the message goes straight to the queue.
            // PERSISTENT: RabbitMQ writes the message to disk (it survives a restart of the broker).
            rabbitTemplate.convertAndSend(MessagingNames.EMAIL_QUEUE, command, message -> {
                message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                return message;
            });
            log.info("Command SendOrderConfirmationEmail {} sent to queue '{}' for order {}",
                    command.messageId(), MessagingNames.EMAIL_QUEUE, event.orderId());
        } catch (Exception e) {
            // The order is already confirmed and the other consumers must still run: log only
            log.error("Sending the e-mail command for order {} failed: {}", event.orderId(), e.getMessage());
        }
    }
}