package com.mlsshop.mls_shop_codefirst.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.core.AnonymousQueue;
import org.springframework.amqp.core.Base64UrlNamingStrategy;
import org.springframework.amqp.core.FanoutExchange;

/** RabbitMQ objects. Only active with app.messaging.enabled=true. */
@Configuration
@ConditionalOnProperty(name = "app.messaging.enabled", havingValue = "true")
public class MessagingConfig {

    private static final Logger log = LoggerFactory.getLogger(MessagingConfig.class);

    /** Messages are written as JSON (readable in the RabbitMQ console). */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    /** The dead letter exchange: receives the messages rejected by the main queue. */
    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(MessagingNames.DEAD_LETTER_EXCHANGE);
    }

    @Bean
    public Queue emailDeadLetterQueue() {
        return QueueBuilder.durable(MessagingNames.EMAIL_DEAD_LETTER_QUEUE).build();
    }

    @Bean
    public Binding emailDeadLetterBinding() {
        return BindingBuilder.bind(emailDeadLetterQueue())
                .to(deadLetterExchange())
                .with(MessagingNames.EMAIL_QUEUE);
    }

    /** The main queue: durable (survives a restart of RabbitMQ); a rejected message goes to the DLQ. */
    @Bean
    public Queue emailQueue() {
        return QueueBuilder.durable(MessagingNames.EMAIL_QUEUE)
                .deadLetterExchange(MessagingNames.DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(MessagingNames.EMAIL_QUEUE)
                .build();
    }

    /** fanout = every queue bound to this exchange receives a copy of each event. */
    @Bean
    public FanoutExchange orderEventsExchange() {
        return new FanoutExchange(MessagingNames.ORDER_EVENTS_EXCHANGE);
    }

    /** One queue PER INSTANCE: exclusive, auto-delete, random name. It disappears when the instance stops. */
    @Bean
    public Queue orderEventsQueue() {
        return new AnonymousQueue(new Base64UrlNamingStrategy("cache."));
    }

    @Bean
    public Binding orderEventsBinding() {
        return BindingBuilder.bind(orderEventsQueue()).to(orderEventsExchange());
    }

    /** Opens a first connection at start-up so the queues exist at once; the app starts even if RabbitMQ is down. */
    @Bean
    public ApplicationRunner declareTopology(AmqpAdmin amqpAdmin) {
        return args -> {
            try {
                amqpAdmin.initialize();
                log.info("RabbitMQ: queues '{}' and '{}' declared (dead letter exchange '{}')",
                        MessagingNames.EMAIL_QUEUE, MessagingNames.EMAIL_DEAD_LETTER_QUEUE,
                        MessagingNames.DEAD_LETTER_EXCHANGE);
            } catch (AmqpException e) {
                log.warn("RabbitMQ is not reachable ({}): messages cannot be sent for now", e.getMessage());
            }
        };
    }
}