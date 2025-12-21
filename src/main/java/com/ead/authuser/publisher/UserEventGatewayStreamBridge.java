package com.ead.authuser.publisher;

import com.ead.authuser.configs.MessageBrokerProperties;
import com.ead.authuser.dto.UserEventDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Component;

@Component
public class UserEventGatewayStreamBridge implements UserEventGateway {

    private final Logger logger = LoggerFactory.getLogger(UserEventGatewayStreamBridge.class);

    private final StreamBridge streamBridge;
    private final MessageBrokerProperties messageBrokerProperties;

    public UserEventGatewayStreamBridge(
            StreamBridge streamBridge,
            MessageBrokerProperties messageBrokerProperties
    ) {
        this.streamBridge = streamBridge;
        this.messageBrokerProperties = messageBrokerProperties;
    }

    @Override
    public void sendUserCreatedEvent(UserEventDto userEventDto) {
        streamBridge.send(messageBrokerProperties.getUserCreatedChannel(), userEventDto);
    }

}