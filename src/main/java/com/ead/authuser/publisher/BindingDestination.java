package com.ead.authuser.publisher;

public enum BindingDestination {

    USER_EVENT_DESTINATION("ead.userevent");

    private final String bindingName;

    BindingDestination(String bindingName) {
        this.bindingName = bindingName;
    }

    public String getBindingName() {
        return bindingName;
    }

}
