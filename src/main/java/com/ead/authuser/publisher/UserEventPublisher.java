package com.ead.authuser.publisher;

import com.ead.authuser.dto.UserEventDto;
import com.ead.authuser.service.impl.UserServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class UserEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final Logger logger = LoggerFactory.getLogger(UserEventPublisher.class);

    public UserEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Value(value = "${ead.broker.exchange.userEvent}")
    private String exchangeUserEvent;

    public void publishUserEvent(UserEventDto userEventDto) {
        //envia ao exchange a mensagem
        rabbitTemplate.convertAndSend(exchangeUserEvent, "", userEventDto);
        logger.info("[PUBLISHER]: user {} sended to fanult exchange: {} ", userEventDto.getUsername(), exchangeUserEvent);
    }

}