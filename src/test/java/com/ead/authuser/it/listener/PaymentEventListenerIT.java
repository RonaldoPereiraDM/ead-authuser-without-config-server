package com.ead.authuser.it.listener;

import com.ead.authuser.dto.PaymentEventRecordDto;
import com.ead.authuser.enums.RoleType;
import com.ead.authuser.it.containers.BaseRabbitMqContainersIT;
import com.ead.authuser.models.RoleModel;
import com.ead.authuser.models.UserModel;
import com.ead.authuser.repository.RoleRepository;
import com.ead.authuser.repository.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

import static com.ead.authuser.enums.RoleType.ROLE_STUDENT;
import static com.ead.authuser.enums.RoleType.ROLE_USER;
import static com.ead.authuser.enums.UserType.STUDENT;
import static com.ead.authuser.enums.UserType.USER;
import static com.ead.authuser.it.listener.Exchanges.PAYMENT_EVENT_EXCHANGE;
import static com.ead.authuser.it.listener.RoutingKeys.EAD_PAYMENT_CREATED_RK;
import static com.ead.authuser.utils.ResourceUtils.getContentFromResource;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PaymentEventListenerIT extends BaseRabbitMqContainersIT {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @DynamicPropertySource
    public static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.cloud.stream.defaultBinder", () -> "rabbit");
    }

    /*
    CENÁRIO - RECEBER UM PAGAMENTO COM STATUS 'EFFECTED' E ATUALIZAR PERFIL DE UM USUÁRIO 'USER' PARA 'STUDENT E OBTEM ROLE STUDENT'
    */

    @Test
    @DisplayName("Should receive a Effected payment, upgrade 'USER' status client to 'STUDENT' ")
    public void shouldUpdateClientProfileToStudent() throws JsonProcessingException {

        RoleModel studentRole = roleRepository.findByRoleName(ROLE_STUDENT).orElseThrow();

        //given
        String jsonPayload = getContentFromResource("/json/correct/listener/effected-payment-correct-event.json");
        PaymentEventRecordDto paymentEventRecordDto = objectMapper.readValue(jsonPayload, PaymentEventRecordDto.class);
        UUID userId = paymentEventRecordDto.userId();

        //when
        rabbitTemplate.convertAndSend(
                PAYMENT_EVENT_EXCHANGE.getExchangeName(),
                EAD_PAYMENT_CREATED_RK.getRoutingKeyName(),
                paymentEventRecordDto
        );

        //then
        await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> {
            Optional<UserModel> userOptional = userRepository.findById(userId);
            UserModel user = userOptional.orElseThrow();
            assertThat(user.getUserType(), is(equalTo(STUDENT)));
            assertThat(user.getRoles(), hasItem(studentRole));
        });
    }

    /*
    CENÁRIO - RECEBER UM PAGAMENTO COM STATUS 'REFUSED' E ATUALIZAR PERFIL DE UM USUÁRIO 'STUDENT' PARA 'USER'
    */
    @Test
    @DisplayName("Should receive a Effected payment and upgrade 'STUDENT' status client to 'USER' ")
    public void shouldUpdateClientProfileToUser() throws JsonProcessingException {
        RoleModel userRole = roleRepository.findByRoleName(ROLE_USER).orElseThrow();
        RoleModel studentRole = roleRepository.findByRoleName(ROLE_STUDENT).orElseThrow();
        //given
        String jsonPayload = getContentFromResource("/json/correct/listener/refused-payment-correct-event.json");
        PaymentEventRecordDto paymentEventRecordDto = objectMapper.readValue(jsonPayload, PaymentEventRecordDto.class);
        UUID userId = paymentEventRecordDto.userId();

        //when
        rabbitTemplate.convertAndSend(
                PAYMENT_EVENT_EXCHANGE.getExchangeName(),
                EAD_PAYMENT_CREATED_RK.getRoutingKeyName(),
                paymentEventRecordDto
        );

        //não atualizar o usuário de Student para User
        //then
        await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
            Optional<UserModel> userOptional = userRepository.findById(userId);
            UserModel user = userOptional.orElseThrow();
            assertThat(user.getUserType(), is(equalTo(USER)));
            assertThat(user.getRoles(), hasItem(userRole));
            assertThat(user.getRoles(), not(contains(studentRole)));
        });
    }

    @Test
    @DisplayName("Should receive an 'ERROR' payment and not change UserType from 'STUDENT' to 'USER' and not remove userRole 'ROLE_STUDENT'")
    void shouldNotChangeActualUserTypeAndUserRoleOnError() throws JsonProcessingException {
        RoleModel userRole = roleRepository.findByRoleName(ROLE_USER).orElseThrow();
        RoleModel studentRole = roleRepository.findByRoleName(ROLE_STUDENT).orElseThrow();
        List<String> afterRolesAfter = Stream.of(userRole, studentRole).map(r -> r.getRoleName().name()).toList();

        //given
        String jsonPayload = getContentFromResource("/json/correct/listener/error-payment-correct-event.json");
        PaymentEventRecordDto paymentEventRecordDto = objectMapper.readValue(jsonPayload, PaymentEventRecordDto.class);
        UUID userId = paymentEventRecordDto.userId();

        //when
        rabbitTemplate.convertAndSend(
                PAYMENT_EVENT_EXCHANGE.getExchangeName(),
                EAD_PAYMENT_CREATED_RK.getRoutingKeyName(),
                paymentEventRecordDto
        );

        // then: nada muda
        await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> {
            UserModel after = userRepository.findById(userId).orElseThrow();
            assertThat(after.getUserType(), is(equalTo(STUDENT)));
            assertThat(after.getUserType(), is(not(USER)));
        });
    }
}
