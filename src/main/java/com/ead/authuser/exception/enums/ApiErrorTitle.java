package com.ead.authuser.exception.enums;

public enum ApiErrorTitle {

    INVALID_DATA("Invalid user data");

    private final String message;

    private ApiErrorTitle(String message){
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}