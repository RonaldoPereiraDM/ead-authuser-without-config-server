package com.ead.authuser.it.containers;

import com.ead.authuser.it.listener.Queues;
import io.restassured.RestAssured;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.cloud.stream.binder.test.TestChannelBinderConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import java.time.Duration;

import static com.ead.authuser.TestProfiles.IT;
import static com.ead.authuser.TestTags.FLYWAY_TAG;
import static com.ead.authuser.it.containers.container_constants.ContainerImagens.POSTGRESQL_CONTAINER_IMAGE;
import static com.ead.authuser.it.containers.container_constants.ContainerImagens.RABBITMQ_CONTAINER_IMAGE;
import static com.ead.authuser.it.listener.Exchanges.PAYMENT_EVENT_EXCHANGE;
import static com.ead.authuser.it.listener.Queues.PAYMENT_EVENT_MS_COURSE_QUEUE;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@ActiveProfiles(IT)
@DisplayName("Containers")
@Tag(FLYWAY_TAG)
public abstract class BaseContainersIT {

    @Autowired
    WebApplicationContext context;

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
    public static RabbitMQContainer rabbitMQContainer = new RabbitMQContainer(RABBITMQ_CONTAINER_IMAGE)
//            .withExchange(PAYMENT_EVENT_EXCHANGE.getExchangeName(), "topic")
//            .withQueue(PAYMENT_EVENT_MS_COURSE_QUEUE.getQueueName())
//            .withBinding(PAYMENT_EVENT_EXCHANGE.getExchangeName(), PAYMENT_EVENT_MS_COURSE_QUEUE.getQueueName())
            ;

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

    @LocalServerPort
    private int port;

    @BeforeEach
    void init(@Autowired Flyway flyway) {
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        RestAssured.port = port;
        RestAssured.basePath = "/ead-authuser";

        flyway.clean();
        flyway.migrate();

        RestAssuredMockMvc.webAppContextSetup(context);

    }

}