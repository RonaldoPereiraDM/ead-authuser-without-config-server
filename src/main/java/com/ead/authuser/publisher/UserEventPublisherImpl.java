package com.ead.authuser.publisher;

import com.ead.authuser.configs.MessageBrokerProperties;
import com.ead.authuser.dto.UserEventDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Component;

@Component
public class UserEventPublisherImpl implements UserEventPublisher{

    private final Logger logger = LoggerFactory.getLogger(UserEventPublisherImpl.class);

    private final StreamBridge streamBridge;
    private final MessageBrokerProperties messageBrokerProperties;

    public UserEventPublisherImpl(
            StreamBridge streamBridge,
            MessageBrokerProperties messageBrokerProperties
    ) {
        this.streamBridge = streamBridge;
        this.messageBrokerProperties = messageBrokerProperties;
    }

    public void publishUserEvent(UserEventDto userEventDto) {
        streamBridge.send(messageBrokerProperties.getUserCreatedChannel(), userEventDto);
        logger.info("[PUBLISHER]: user {} sended to fanult exchange: {} ", userEventDto.getUsername(), messageBrokerProperties.getUserCreatedChannel());
    }

}