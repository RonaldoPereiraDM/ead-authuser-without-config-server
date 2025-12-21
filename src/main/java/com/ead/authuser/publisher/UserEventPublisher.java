package com.ead.authuser.publisher;

import com.ead.authuser.dto.UserEventDto;
import com.ead.authuser.service.impl.UserServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

public interface UserEventPublisher {

    void publishUserEvent(UserEventDto userEventDto);

}