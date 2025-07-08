package com.ead.authuser.integration_tests.service;

import com.ead.authuser.dto.UserRecordDto;
import com.ead.authuser.models.UserModel;
import com.ead.authuser.repository.UserRepository;
import com.ead.authuser.service.RoleService;
import com.ead.authuser.service.impl.UserServiceImpl;
import com.ead.authuser.utils.factory.UserFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.IOException;
import java.time.Duration;

import static com.ead.authuser.TestProfiles.IT;
import static com.ead.authuser.TestTags.FLYWAY_TAG;
import static com.ead.authuser.integration_tests.container_constants.ContainerImagens.POSTGRESQL_CONTAINER_IMAGE;
import static com.ead.authuser.integration_tests.container_constants.ContainerImagens.RABBITMQ_CONTAINER_IMAGE;
import static com.ead.authuser.integration_tests.container_constants.RabbitMQConstantCommands.*;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Testcontainers
@ActiveProfiles(IT)
@DisplayName("UserServiceImpl: tests with PostgreSQL, RabbitMQ Testcontainers database and whole Spring context")
@Tag(FLYWAY_TAG)
public class UserServiceImplIT {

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
    private UserServiceImpl userServiceImpl;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleService roleService;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @BeforeEach
    void init() {

    }

    @Test
    @DisplayName("Should create rabbitMQ container with 'ead.userevent' exchange")
    public void shouldCreateRabbitMQContainerWithExchange() throws IOException, InterruptedException {
        String resultCommand = rabbitMQContainer.execInContainer(RABBITMQCTL_LIST_EXCHANGES).getStdout();
        assertTrue(resultCommand.contains(USER_EVENT_EXCHANGE));
    }

    @Test
    @DisplayName("Should create RabbitMQ container with 'ead.userevent' fanout exchange")
    public void shouldCreateRabbitMQContainerWithEadUserEventFanoutExchange() throws IOException, InterruptedException {
        String resultCommand = rabbitMQContainer.execInContainer(RABBITMQCTL_LIST_EXCHANGES).getStdout();
        assertThat(resultCommand).containsPattern(USER_EVENT_EXCHANGE + FANOUT_EXCHANGE_TYPE);
    }

    @Test
    @DisplayName("Should create RabbitMQ container with a 'ead.paymentevent' exchange")
    public void shouldCreateRabbitMQContainerWithEadPaymentEventFanoutExchange() throws IOException, InterruptedException {
        String resultCommand = rabbitMQContainer.execInContainer(RABBITMQCTL_LIST_EXCHANGES).getStdout();
        assertTrue(resultCommand.contains(PAYMENT_EVENT_EXCHANGE));
    }

    @Test
    @DisplayName("Should create RabbitMQ container with 'ead.paymentevent' fanout exchange")
    public void shouldCreateRabbitMQContainerFanoutExchange() throws IOException, InterruptedException {
        String resultCommand = rabbitMQContainer.execInContainer(RABBITMQCTL_LIST_EXCHANGES).getStdout();
        assertThat(resultCommand).containsPattern(PAYMENT_EVENT_EXCHANGE + FANOUT_EXCHANGE_TYPE);
    }

    @Test
    @DisplayName("Should create RabbitMQ container with 'ead. paymentevent. ms. authuser' queue")
    public void shouldCreateRabbitMQContainerWithAQueue() throws IOException, InterruptedException {
        String resultCommand = rabbitMQContainer.execInContainer(RABBITMQCTL_LIST_QUEUES).getStdout();
        assertTrue(resultCommand.contains(USER_EVENT_MS_PAYMENT_QUEUE));
    }

    @Test
    @DisplayName("Should register a user")
    public void registerUser() {

        String username = "maria_santos";
        String email = "maria@email.com";
        String password = "senha";
        String fullName = "Maria Santos";
        String phoneNumber = "011 98545 7565";
        String imageUrl = "www.aws.com/dfsodnfjosdnfo34j.jpg";

        UserRecordDto userRecordDto = UserFactory.builder()
                .userName(username)
                .email(email)
                .password(password)
                .fullName(fullName)
                .phoneNumber(phoneNumber)
                .imageUrl(imageUrl)
                .buildUserRegistrationPost();

        UserModel userModel = userServiceImpl.registerUser(userRecordDto);
        assertNotNull(userModel.getUserId());
    }

}