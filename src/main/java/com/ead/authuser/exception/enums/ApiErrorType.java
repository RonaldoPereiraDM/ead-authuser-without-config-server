package com.ead.authuser.exception.enums;

public enum ApiErrorType {

    INVALID_DATA("https://ead-platform.com/problems/invalid-data");

    private final String message;

    private ApiErrorType(String message){
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
