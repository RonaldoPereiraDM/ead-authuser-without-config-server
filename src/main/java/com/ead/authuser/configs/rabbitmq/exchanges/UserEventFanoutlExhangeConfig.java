package com.ead.authuser.configs.rabbitmq.exchanges;

import org.springframework.amqp.core.FanoutExchange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

//@Configuration
public class UserEventFanoutlExhangeConfig {

    @Value(value = "${ead.broker.exchange.userEvent}")
    private String exchangeUserEvent;

    @Bean
    public FanoutExchange fanoutExchange() {
        return new FanoutExchange(exchangeUserEvent);
    }

}
