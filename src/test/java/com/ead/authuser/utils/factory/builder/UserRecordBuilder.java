package com.ead.authuser.utils.factory.builder;

import com.ead.authuser.dto.UserRecordDto;

public class UserRecordBuilder {

    private String username;
    private String email;
    private String password;
    private String oldPassword;
    private String fullName;
    private String phoneNumber;
    private String imageUrl;

    public UserRecordBuilder userName(String username) {
        this.username = username;
        return this;
    }

    public UserRecordBuilder email(String email) {
        this.email = email;
        return this;
    }

    public UserRecordBuilder password(String password) {
        this.password = password;
        return this;
    }

    public UserRecordBuilder oldPassword(String oldPassword) {
        this.oldPassword = oldPassword;
        return this;
    }

    public UserRecordBuilder fullName(String fullName) {
        this.fullName = fullName;
        return this;
    }

    public UserRecordBuilder phoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        return this;
    }

    public UserRecordBuilder imageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
        return this;
    }

    public UserRecordDto buildUserRegistrationPost() {
        return new UserRecordDto(username, email, password, null, fullName, phoneNumber, imageUrl);
    }

    public UserRecordDto buildUserPasswordPut() {
        return new UserRecordDto(null, null, password, oldPassword, null, null, null);
    }

    public UserRecordDto buildUserImagePut() {
        return new UserRecordDto(null, null, null, null, null, null, imageUrl);
    }

    public UserRecordDto buildUserUserPut() {
        return new UserRecordDto(null, null, null, null, fullName, phoneNumber, null);
    }

}