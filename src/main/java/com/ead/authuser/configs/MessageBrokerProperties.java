package com.ead.authuser.configs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class MessageBrokerProperties {

    /*
    Essa classe para desaclopar detalhes do rabbitmq (menções diretas dos nomes de exchanges e filas) da implementação do Publisher UserEventPublisherImpl
    */
    private static final String userCreatedChannel = "ead.userevent";
    private static final String paymentCreatedChannel = "ead.paymentevent";
    private static final String paymentEventQueue = "ead.paymentevent.ms.authuser";

    public String getUserCreatedChannel() {
        return userCreatedChannel;
    }

    public String getPaymentCreatedChannel() {
        return paymentCreatedChannel;
    }

    public String getPaymentEventQueue() {
        return paymentEventQueue;
    }

}