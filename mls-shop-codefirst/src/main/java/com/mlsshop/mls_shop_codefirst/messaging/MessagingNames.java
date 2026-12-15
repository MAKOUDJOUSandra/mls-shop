package com.mlsshop.mls_shop_codefirst.messaging;

/** The names of the RabbitMQ objects (a constant avoids typing mistakes, like CacheNames). */
public final class MessagingNames {

    /** Queue of the commands "send the confirmation e-mail" (Exercise 2). */
    public static final String EMAIL_QUEUE = "commands.email";

    /** Dead letter exchange and queue: where the messages that failed are moved. */
    public static final String DEAD_LETTER_EXCHANGE = "commands.dlx";
    public static final String EMAIL_DEAD_LETTER_QUEUE = "commands.email.dlq";

    /** fanout exchange where the events of the orders are copied for every instance. */
    public static final String ORDER_EVENTS_EXCHANGE = "events.orders";

    private MessagingNames() {
    }
}