package com.ead.authuser.integration_tests.container_constants;

public class RabbitMQConstantCommands {
    public static final String[] RABBITMQCTL_LIST_QUEUES = {"rabbitmqctl", "list_queues"};
    public static final String[] RABBITMQCTL_LIST_EXCHANGES = {"rabbitmqctl", "list_exchanges"};
    public static final String[] RABBITMQCTL_LIST_BINDINGS = {"rabbitmqctl", "list_bindings"};
    public static final String USER_EVENT_EXCHANGE = "ead.userevent";
    public static final String PAYMENT_EVENT_EXCHANGE = "ead.paymentevent";
    public static final String FANOUT_EXCHANGE_TYPE = "\\s+fanout";
    public static final String TOPIC_EXCHANGE_TYPE = "\\s+topic";
    public static final String USER_EVENT_MS_PAYMENT_QUEUE = "ead.paymentevent.ms.authuser";
}
