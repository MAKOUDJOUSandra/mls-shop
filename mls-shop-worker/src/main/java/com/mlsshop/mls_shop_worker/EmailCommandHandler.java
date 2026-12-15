package com.mlsshop.mls_shop_worker;

import com.rabbitmq.client.Channel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;

/** Processes the commands "send the confirmation e-mail" (manual acknowledgement). */
@Component
public class EmailCommandHandler {

    private static final Logger log = LoggerFactory.getLogger(EmailCommandHandler.class);

    private final String workerName;
    private final long delayMs;

    public EmailCommandHandler(@Value("${worker.name}") String workerName,
                               @Value("${worker.email.delay-ms}") long delayMs) {
        this.workerName = workerName;
        this.delayMs = delayMs;
    }

    @RabbitListener(queues = WorkerMessagingConfig.EMAIL_QUEUE, ackMode = "MANUAL")
    public void handle(SendOrderConfirmationEmail command, Channel channel,
                       @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) throws IOException {
        log.info("[{}] command {} received (order {})", workerName, command.messageId(), command.orderId());
        try {
            sendEmail(command);
            // The ack comes AFTER the processing: if the Worker dies before, the message is delivered again
            channel.basicAck(deliveryTag, false);
            log.info("[{}] command {} processed -> ack", workerName, command.messageId());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("[{}] command {} interrupted before the ack: it will be delivered again",
                    workerName, command.messageId());
        } catch (Exception e) {
            // Permanent error: trying again cannot help. requeue=false -> the message goes to the DLQ
            channel.basicNack(deliveryTag, false, false);
            log.warn("[{}] command {} rejected -> DLQ: {}", workerName, command.messageId(), e.getMessage());
        }
    }

    /** Simulation of the sending of an e-mail. */
    private void sendEmail(SendOrderConfirmationEmail command) throws InterruptedException {
        if (command.email() == null || !command.email().contains("@")) {
            throw new IllegalArgumentException("invalid e-mail address '" + command.email() + "'");
        }
        Thread.sleep(delayMs);
        log.info("[{}] E-mail sent to {}: Hello {}, your order n° {} is confirmed, total {}",
                workerName, command.email(), command.firstName(), command.orderId(), command.total());
    }
}