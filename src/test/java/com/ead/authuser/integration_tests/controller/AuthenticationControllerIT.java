package com.ead.authuser.integration_tests.controller;

import com.ead.authuser.models.RoleModel;
import com.ead.authuser.models.UserModel;
import com.ead.authuser.repository.RoleRepository;
import com.ead.authuser.repository.UserRepository;
import io.restassured.RestAssured;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;


import static com.ead.authuser.enums.RoleType.*;
import static org.hamcrest.MatcherAssert.assertThat;

import java.time.Duration;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

import static com.ead.authuser.TestProfiles.IT;
import static com.ead.authuser.TestTags.FLYWAY_TAG;
import static com.ead.authuser.enums.UserStatus.ACTIVE;
import static com.ead.authuser.enums.UserType.ADMIN;
import static com.ead.authuser.integration_tests.container_constants.ContainerImagens.POSTGRESQL_CONTAINER_IMAGE;
import static com.ead.authuser.integration_tests.container_constants.ContainerImagens.RABBITMQ_CONTAINER_IMAGE;
import static com.ead.authuser.utils.ResourceUtils.getContentFromResource;
import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.contains;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.http.HttpStatus.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@ActiveProfiles(IT)
@DisplayName("AuthencationController: tests with PostgreSQL, RabbitMQ Testcontainers database and whole Spring context")
@Tag(FLYWAY_TAG)
public class AuthenticationControllerIT {

    /*
PostgreSQL Contâiner
This is needed because it's the only way i found to executa an 'init.sql'
to avoid flyway use the default 'public' squeme of PostgreSQL
*/
    @Container
    static PostgreSQLContainer<?> postgresContainer = new PostgreSQLContainer<>(POSTGRESQL_CONTAINER_IMAGE)
            .withDatabaseName("ead-authuser-v2")
            .withUsername("ronaldo")
            .withPassword("ronaldo")
            .withInitScript("init.sql") // Busca automaticamente em src/test/resources/
            .withStartupTimeout(Duration.ofMinutes(3))
            .withConnectTimeoutSeconds(60);

    //RabbitMQ Contâiner
    @Container
    public static RabbitMQContainer rabbitMQContainer = new RabbitMQContainer(RABBITMQ_CONTAINER_IMAGE);

    @DynamicPropertySource
    public static void properties(DynamicPropertyRegistry registry) {
        // Configurações do PostgreSQL
        registry.add("spring.datasource.url", postgresContainer::getJdbcUrl);
        registry.add("spring.datasource.username", postgresContainer::getUsername);
        registry.add("spring.datasource.password", postgresContainer::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");

        // Configurações do Flyway (mesmas do datasource)
        registry.add("spring.flyway.url", postgresContainer::getJdbcUrl);
        registry.add("spring.flyway.user", postgresContainer::getUsername);
        registry.add("spring.flyway.password", postgresContainer::getPassword);

        // Configurações do RabbitMQ
        registry.add("spring.rabbitmq.host", rabbitMQContainer::getHost);
        registry.add("spring.rabbitmq.username", rabbitMQContainer::getAdminUsername);
        registry.add("spring.rabbitmq.password", rabbitMQContainer::getAdminPassword);
        registry.add("spring.rabbitmq.port", rabbitMQContainer::getFirstMappedPort);
    }

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @LocalServerPort
    private int port;

    @BeforeEach
    void init(@Autowired Flyway flyway) {
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        RestAssured.port = port;
        RestAssured.basePath = "/ead-authuser";

        flyway.clean();
        flyway.migrate();
    }

    private final String correctUserToRegisterJson = getContentFromResource("/json/correct/register_user.json");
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

    @Test
    @DisplayName("Should return 200 OK when user is registered")
    public void shouldReturnOK() {

        given()
                .body(correctUserToRegisterJson)
                .contentType(JSON)
                .accept(JSON)
        .when()
                .post("/auth/signup")
        .then()
                .statusCode(OK.value());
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

    //@ParameterizedTest
    @DisplayName("Should login user with a valide JWT")
    public void shouldLoginUserWithAValideJWT(){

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
