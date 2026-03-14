package com.ead.authuser.it.controller;

import com.ead.authuser.dto.UserEventDto;
import com.ead.authuser.it.containers.BaseContainersIT;
import com.ead.authuser.models.RoleModel;
import com.ead.authuser.models.UserModel;
import com.ead.authuser.repository.RoleRepository;
import com.ead.authuser.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.binder.test.OutputDestination;
import org.springframework.cloud.stream.binder.test.TestChannelBinderConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.messaging.Message;


import static com.ead.authuser.enums.RoleType.*;
import static com.ead.authuser.enums.UserType.USER;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.IOException;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

import static com.ead.authuser.enums.UserStatus.ACTIVE;
import static com.ead.authuser.enums.UserType.ADMIN;
import static com.ead.authuser.utils.ResourceUtils.getContentFromResource;
import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;

import static org.hamcrest.Matchers.*;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.http.HttpStatus.*;

@Import(TestChannelBinderConfiguration.class)
public class AuthenticationControllerIT extends BaseContainersIT {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private OutputDestination outputDestination;

    @Autowired
    private ObjectMapper objectMapper;

    private final static String correctUserToRegisterJson = getContentFromResource("/json/correct/register_user.json");
    private final static String correctUserToRegisterJsonWithEmptyEmail = getContentFromResource("/json/incorrect/registerUser/register_user_empty_email.json");
    private final static String correctUserToRegisterJsonWithEmptyFullName = getContentFromResource("/json/incorrect/registerUser/register_user_empty_fullName.json");
    //imageURl is valid only update image endpoint
    private final static String correctUserToRegisterJsonWithEmptyImageUrl = getContentFromResource("/json/incorrect/registerUser/register_user_empty_imageUrl.json");
    private final static String correctUserToRegisterJsonWithEmptyPassword = getContentFromResource("/json/incorrect/registerUser/register_user_empty_password.json");
    private final static String correctUserToRegisterJsonWithEmptyPhoneNumber = getContentFromResource("/json/incorrect/registerUser/register_user_empty_phoneNumber.json");
    private final static String correctUserToRegisterJsonWithEmptyUserName = getContentFromResource("/json/incorrect/registerUser/register_user_empty_userName.json");
    private final static String correctUserToRegisterJsonWithMinUserName = getContentFromResource("/json/incorrect/registerUser/register_min_userName.json");
    private final static String correctUserToRegisterJsonWithMaxUserName = getContentFromResource("/json/incorrect/registerUser/register_max_userName.json");

    private final static String userLogin = getContentFromResource("/json/correct/userLogin/userLogin.json");
    private final static String userAdminLogin = getContentFromResource("/json/correct/userLogin/adminUserLogin.json");
    private final static String userInstructorLogin = getContentFromResource("/json/correct/userLogin/instructorUserLogin.json");
    private final static String userStudentLogin = getContentFromResource("/json/correct/userLogin/studentUserLogin.json");

    private final String correctAdminUserToRegisterJson = getContentFromResource("/json/correct/register_admin_user.json");

    private static final String USER_EVENT_BINDING_NAME = "ead.userevent";

    @Test
    @DisplayName("Should return 200 OK when user is registered")
    public void shouldReturnOK() throws IOException {

        UserModel userModel =
        given()
                .body(correctUserToRegisterJson)
                .contentType(JSON)
                .accept(JSON)
        .when()
                .post("/auth/signup")
        .then()
                .statusCode(CREATED.value())
                .body("userId", notNullValue())
                .body("userName", equalTo("ronaldomelo"))
                .body("email", equalTo("ronaldo@pereiramelo.com"))
                .body("fullName", equalTo("Ronaldo Melo"))
                .body("userStatus", equalTo(ACTIVE.name()))
                .body("userType", equalTo(USER.name()))
                .body("phoneNumber", equalTo("93 99124 9586"))
                .body("creationDate", notNullValue())
                .body("lastUpdateDate", notNullValue())
        .extract()
                .as(UserModel.class);

        Message<byte[]> outputMessage = outputDestination.receive(0, USER_EVENT_BINDING_NAME);
        assertThat(outputMessage).isNotNull();
        UserEventDto userEventDto = objectMapper.readValue(outputMessage.getPayload(), UserEventDto.class);

        assertThat(userEventDto.getUserId()).isNotNull();
        assertThat(userEventDto.getUsername()).isEqualTo(userModel.getUserName());
        assertThat(userEventDto.getEmail()).isEqualTo(userModel.getEmail());
        assertThat(userEventDto.getFullName()).isEqualTo(userModel.getFullName());
        assertThat(userEventDto.getUserStatus()).isEqualTo(userModel.getUserStatus().name());
        assertThat(userEventDto.getUserType()).isEqualTo(userModel.getUserType().name());
        assertThat(userEventDto.getPhoneNumber()).isEqualTo(userModel.getPhoneNumber());
        assertThat(userEventDto.getImageUrl()).isEqualTo(userModel.getImageUrl());
        assertThat(userEventDto.getActionType()).isEqualTo("CREATE");

    }

    @ParameterizedTest
    @DisplayName("Should return 400 BAD REQUEST for invalid request bodies when save user")
    @MethodSource("provideResponseBodiesWithInvalidFields")
    public void shouldReturnBadRequestWhenSaveUser(String requestBody) {
        given()
                .body(requestBody)
                .contentType(JSON)
                .accept(JSON)
        .when()
                .post("/auth/signup")
        .then()
                .statusCode(BAD_REQUEST.value());
    }

    //quando voltar - continuar olhando exemplo de teste da documentação, deixei o link nas anotações do rest assure
    @ParameterizedTest
    @DisplayName("Should return 200 OK when any user type get your token")
    @MethodSource("provideRequestBodiesWithUserDataToLogin")
    public void shouldReturnOKWhenUserGetYourToken(String requestBody) {
        given()
                .body(requestBody)
                .contentType(JSON)
                .accept(JSON)
        .when()
                .post("/auth/login")
        .then()
                .statusCode(CREATED.value());
    }

    @Test
    @DisplayName("Should save user as admin")
    public void shouldSaveUserAsAdmin(){

        String userId = given()
                .body(correctAdminUserToRegisterJson)
                .contentType(JSON)
                .accept(JSON)
        .when()
                .post("/auth/signup/admin/user")
        .then()
                .statusCode(CREATED.value())
        .extract()
                .path("userId");

        //check how is saved
        Optional<UserModel> userModel = userRepository.findById(UUID.fromString(userId));
        assertTrue(userModel.isPresent());

        UserModel userModelOp = userModel.get();
        assertEquals(ADMIN, userModelOp.getUserType());
        assertEquals(ACTIVE, userModelOp.getUserStatus());

        Set<RoleModel> userAdminRoles = userModelOp.getRoles();
        RoleModel roleModel = new RoleModel();
        roleModel.setRoleName(ROLE_ADMIN);
        boolean hasAdminRole = userAdminRoles.stream()
                .map(RoleModel::getRoleName)
                .anyMatch(ur -> ur.equals(roleModel.getRoleName()));

        roleModel.setRoleName(ROLE_USER);
        boolean hasNoUserRole = userAdminRoles.stream()
                .map(RoleModel::getRoleName)
                .anyMatch(ur -> ur.equals(roleModel.getRoleName()));

        roleModel.setRoleName(ROLE_INSTRUCTOR);
        boolean hasNoInstructorRole = userAdminRoles.stream()
                .map(RoleModel::getRoleName)
                .anyMatch(ur -> ur.equals(roleModel.getRoleName()));

        roleModel.setRoleName(ROLE_STUDENT);
        boolean hasNoStudentRole = userAdminRoles.stream()
                .map(RoleModel::getRoleName)
                .anyMatch(ur -> ur.equals(roleModel.getRoleName()));

        assertTrue(hasAdminRole);
        assertFalse(hasNoUserRole);
        assertFalse(hasNoInstructorRole);
        assertFalse(hasNoStudentRole);

        //other to check user admin contains an admin role
        RoleModel adminRole = roleRepository.findByRoleName(ROLE_ADMIN).get();
        assertThat(userAdminRoles, hasItem(adminRole));

        Optional<RoleModel> roleUser = roleRepository.findByRoleName(ROLE_USER);
        Optional<RoleModel> roleInstructor = roleRepository.findByRoleName(ROLE_INSTRUCTOR);
        Optional<RoleModel> roleStudent = roleRepository.findByRoleName(ROLE_STUDENT);
        assertThat(userAdminRoles, not(contains(roleUser, roleInstructor, roleStudent)));
    }

    @ParameterizedTest
    @DisplayName("Should return 400 BAD REQUEST for invalid request bodies when save admin user")
    @MethodSource("provideResponseBodiesWithInvalidFields")
    public void shouldReturnBadRequestWhenSaveAdmin(String requestBody) {
        given()
                .body(requestBody)
                .contentType(JSON)
                .accept(JSON)
        .when()
                .post("/auth/signup/admin/user")
        .then()
                .statusCode(BAD_REQUEST.value());
    }

    private static Stream<Arguments> provideResponseBodiesWithInvalidFields() {
        return Stream.of(
                Arguments.of(correctUserToRegisterJsonWithEmptyEmail),
                Arguments.of(correctUserToRegisterJsonWithEmptyFullName),
                Arguments.of(correctUserToRegisterJsonWithEmptyPassword),
                Arguments.of(correctUserToRegisterJsonWithEmptyPhoneNumber),
                Arguments.of(correctUserToRegisterJsonWithEmptyUserName),
                Arguments.of(correctUserToRegisterJsonWithMinUserName),
                Arguments.of(correctUserToRegisterJsonWithMaxUserName)
        );
    }

    private static Stream<Arguments> provideRequestBodiesWithUserDataToLogin() {
        return Stream.of(
                Arguments.of(userLogin),
                Arguments.of(userAdminLogin),
                Arguments.of(userInstructorLogin),
                Arguments.of(userStudentLogin)
        );
    }

}
