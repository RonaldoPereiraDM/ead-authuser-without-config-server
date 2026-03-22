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
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

import static com.ead.authuser.enums.RoleType.ROLE_STUDENT;
import static com.ead.authuser.enums.UserType.STUDENT;
import static com.ead.authuser.enums.UserType.USER;

@Component("paymentEventListener")
public class PaymentEventListener implements Consumer<PaymentEventRecordDto> {

    private final Logger logger = LoggerFactory.getLogger(PaymentEventListener.class);

    private final UserService userService;
    private final RoleService roleService;

    public PaymentEventListener(
            UserService userService,
            RoleService roleService
    ) {
        this.userService = userService;
        this.roleService = roleService;
    }

    @Override
    public void accept(PaymentEventRecordDto paymentEventRecordDto) {
        Optional.ofNullable(paymentEventRecordDto).ifPresentOrElse(
                paymentDtoOp -> {
                    logger.info("[LISTENER] Received payment user: {}", paymentDtoOp.paymentId());
                    Optional<UserModel> userModelOptional = userService.findbyId(paymentDtoOp.userId());
                    if(userModelOptional.isPresent()){
                        logger.info("[LISTENER] Find userId consult with payloadEventUserId");
                        UserModel userModel = userModelOptional.get();
                        RoleModel roleModel = roleService.findByRoleName(ROLE_STUDENT);
                        UserModel updated;

                        UserType userType = userModel.getUserType();
                        Set<RoleModel> userRoles = userModel.getRoles();
                        switch (PaymentControl.valueOf(paymentDtoOp.paymentControl())) {
                            case EFFECTED -> {
                                if (userType.equals(USER)) {
                                    userModel.setUserType(STUDENT);
                                    userRoles.add(roleModel);
                                    updated = userService.updateUserByPaymentEvents(userModel);
                                    logger.info("[LISTENER] User {} was updated with userType {}", userModel.getUserId(), updated.getUserType());
                                }
                            }
                            case REFUSED -> {
                                if (userType.equals(STUDENT)) {
                                    userModel.setUserType(USER);
                                    userRoles.remove(roleModel);
                                    updated = userService.updateUserByPaymentEvents(userModel);
                                    logger.info("[LISTENER] User {} was updated with userType {}", userModel.getUserId(), updated.getUserType());
                                }
                            }
                            case ERROR -> logger.error("Payment with ERROR userId: {}", paymentDtoOp.userId());
                        }
                    }

                },
                () -> logger.info("[LISTENER] Payload event was null")
        );
    }
}
