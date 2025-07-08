package com.ead.authuser.integration_tests.configs;

import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.ConnectionFactory;
import org.jetbrains.annotations.NotNull;
import org.testcontainers.containers.RabbitMQContainer;

public class RabbitMQConnectionConfig {

    public static AMQP.@NotNull BasicProperties defineMessageProperties() {
        return new AMQP.BasicProperties.Builder()
                .contentType("application/json")
                .build();
    }

    public static ConnectionFactory createConnectionFactory(RabbitMQContainer container) {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(container.getHost());
        factory.setPort(container.getAmqpPort());
        factory.setUsername(container.getAdminUsername());
        factory.setPassword(container.getAdminPassword());
        return factory;
    }

}
