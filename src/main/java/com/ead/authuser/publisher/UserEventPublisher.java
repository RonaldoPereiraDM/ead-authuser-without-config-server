package com.ead.authuser.publisher;

import com.ead.authuser.dto.UserEventDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

import static com.ead.authuser.publisher.BindingDestination.USER_EVENT_DESTINATION;
import static com.ead.authuser.publisher.EventRoutingKey.USER_CREATED;

@Component
public class UserEventPublisher {

    private final Logger logger = LoggerFactory.getLogger(UserEventPublisher.class);

    private final StreamBridge streamBridge;

    public UserEventPublisher(
            StreamBridge streamBridge
    ) {
        this.streamBridge = streamBridge;
    }

    public void publishUserEvent(UserEventDto userEventDto) {
        Message<UserEventDto> message = MessageBuilder.withPayload(userEventDto)
                .setHeader("routingKey", USER_CREATED.getKey())
                .build();
        boolean isSent = streamBridge.send(USER_EVENT_DESTINATION.getBindingName(), message);
        logger.info("[PUBLISHER] User send to events channel: {}", isSent);
    }

}