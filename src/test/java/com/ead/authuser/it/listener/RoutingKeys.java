package com.ead.authuser.it.listener;

public enum RoutingKeys {

    EAD_PAYMENT_CREATED_RK("ead.payment.created");

    private final String routingKeyName;

    RoutingKeys(String routingKeyName) {
        this.routingKeyName = routingKeyName;
    }

    public String getRoutingKeyName() {
        return routingKeyName;
    }
}
