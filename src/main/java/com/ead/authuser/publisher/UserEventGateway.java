package com.ead.authuser.publisher;

import com.ead.authuser.dto.UserEventDto;

public interface UserEventGateway {

    void sendUserCreatedEvent(UserEventDto userEventDto);

}