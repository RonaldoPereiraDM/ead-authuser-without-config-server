package DataBuilder;

import com.ead.authuser.enums.UserStatus;
import com.ead.authuser.enums.UserType;
import com.ead.authuser.models.RoleModel;
import com.ead.authuser.models.UserModel;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

public class UserTestDataBuilder {

    public static final String DEFAULT_USERNAME = "masterMaster";
    public static final String DEFAULT_EMAIL = "masterMaster@gmail.com";
    public static final String DEFAULT_PASSWORD = "!@#$%&&%$#@#RON1111";
    public static final String DEFAULT_FULL_NAME = "Master Master";

    private final UserModel user;

    private UserTestDataBuilder() {
        this.user = new UserModel();
        this.user.setUserName(DEFAULT_USERNAME);
        this.user.setEmail(DEFAULT_EMAIL);
        this.user.setPassword(DEFAULT_PASSWORD);
        this.user.setFullName(DEFAULT_FULL_NAME);
        this.user.setUserType(UserType.USER);
        this.user.setUserStatus(UserStatus.ACTIVE);
        this.user.setCreationDate(LocalDateTime.now());
        this.user.setLastUpdateDate(LocalDateTime.now());
        this.user.setRoles(new HashSet<>());
    }

    public static UserTestDataBuilder aDefaultUser() {
        return new UserTestDataBuilder();
    }

    public UserTestDataBuilder withUserName(String userName) {
        this.user.setUserName(userName);
        return this;
    }

    public UserTestDataBuilder withEmail(String email) {
        this.user.setEmail(email);
        return this;
    }

    public UserTestDataBuilder withPassword(String password) {
        this.user.setPassword(password);
        return this;
    }

    public UserTestDataBuilder withFullName(String fullName) {
        this.user.setFullName(fullName);
        return this;
    }

    public UserTestDataBuilder withRoles(Set<RoleModel> roles) {
        this.user.setRoles(roles);
        return this;
    }

    public UserTestDataBuilder withRole(RoleModel role) {
        if (this.user.getRoles() == null) {
            this.user.setRoles(new HashSet<>());
        }
        this.user.getRoles().add(role);
        return this;
    }

    public UserTestDataBuilder withUserType(UserType userType) {
        this.user.setUserType(userType);
        return this;
    }

    public UserTestDataBuilder withUserStatus(UserStatus userStatus) {
        this.user.setUserStatus(userStatus);
        return this;
    }

    public UserTestDataBuilder withImageUrl(String imageUrl) {
        this.user.setImageUrl(imageUrl);
        return this;
    }

    public UserTestDataBuilder withPhoneNumber(String phoneNumber) {
        this.user.setPhoneNumber(phoneNumber);
        return this;
    }

    public UserModel build() {
        return this.user;
    }
}