package com.ead.authuser.utils.factory;

import com.ead.authuser.dto.UserRecordDto;
import com.ead.authuser.enums.UserStatus;
import com.ead.authuser.enums.UserType;
import com.ead.authuser.models.UserModel;
import com.ead.authuser.utils.factory.builder.UserRecordBuilder;

import java.util.UUID;

public class UserFactory {

    public static UserModel createUser(UUID userId, String userName, String email, String password,
                                       String fullName, UserType userType, UserStatus userStatus,
                                       String phoneNumber, String imageUrl) {
        UserModel user = new UserModel();
        user.setUserId(userId);
        user.setUserName(userName);
        user.setEmail(email);
        user.setPassword(password);
        user.setFullName(fullName);
        user.setUserType(userType);
        user.setUserStatus(userStatus);
        user.setPhoneNumber(phoneNumber);
        user.setImageUrl(imageUrl);

        return user;
    }

    public static UserRecordBuilder builder() {
        return new UserRecordBuilder();
    }

}
