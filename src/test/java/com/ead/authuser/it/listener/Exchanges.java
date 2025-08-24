package com.ead.authuser.it.listener;

public enum Exchanges {

    PAYMENT_EVENT_EXCHANGE("ead.payment.event");

    private String exchangeName;

    private Exchanges(String exchangeName){
        this.exchangeName = exchangeName;
    }

    public String getExchangeName() {
        return exchangeName;
    }
}
