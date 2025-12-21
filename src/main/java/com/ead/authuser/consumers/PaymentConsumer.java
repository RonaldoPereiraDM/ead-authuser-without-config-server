package com.ead.authuser.consumers;

import com.ead.authuser.dto.PaymentEventRecordDto;
import com.ead.authuser.enums.PaymentControl;
import com.ead.authuser.enums.UserType;
import com.ead.authuser.models.RoleModel;
import com.ead.authuser.models.UserModel;
import com.ead.authuser.service.RoleService;
import com.ead.authuser.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Set;

import static com.ead.authuser.enums.RoleType.ROLE_STUDENT;
import static com.ead.authuser.enums.UserType.STUDENT;
import static com.ead.authuser.enums.UserType.USER;
import static org.springframework.amqp.core.ExchangeTypes.FANOUT;

//@Component
public class PaymentConsumer {

    private final Logger logger = LoggerFactory.getLogger(PaymentConsumer.class);

    private final UserService userService;
    private final RoleService roleService;

    public PaymentConsumer(
            UserService userService,
            RoleService roleService
    ) {
        this.userService = userService;
        this.roleService = roleService;
    }

//    @RabbitListener(
//            bindings = @QueueBinding
//                    (
//                            value = @Queue(
//                                    value = "${ead.broker.queue.paymentEventQueue.name}",
//                                    durable = "true"
//                            ),
//                            exchange = @Exchange(
//                                    value = "${ead.broker.exchange.paymentEvent}",
//                                    type = FANOUT,
//                                    ignoreDeclarationExceptions = "true"
//                            )
//                    ))
    public void listentUserEvent(@Payload PaymentEventRecordDto paymentEventRecordDto) {
//        logger.info("[CONSUMER] Received payment user: {}", paymentEventRecordDto.paymentId());
//        UserModel userModel = userService.findbyId(paymentEventRecordDto.userId()).get();
//        RoleModel roleModel = roleService.findByRoleName(ROLE_STUDENT);
//
//        UserType userType = userModel.getUserType();
//        Set<RoleModel> userRoles = userModel.getRoles();
//        switch (PaymentControl.valueOf(paymentEventRecordDto.paymentControl())) {
//            case EFFECTED -> {
//                if (userType.equals(USER)) {
//                    userModel.setUserType(STUDENT);
//                    userRoles.add(roleModel);
//                    userService.updateUserByPaymentEvents(userModel);
//                    logger.info("[CONSUMER] User type {}", STUDENT);
//                }
//            }
//            case REFUSED -> {
//                if (userType.equals(STUDENT)) {
//                    userModel.setUserType(USER);
//                    userRoles.remove(roleModel);
//                    userService.updateUserByPaymentEvents(userModel);
//                    logger.info("[CONSUMER] User type {}", USER);
//                }
//            }
//            case ERROR -> logger.error("Payment with ERROR userId: {}", paymentEventRecordDto.userId());
//        }
    }
}