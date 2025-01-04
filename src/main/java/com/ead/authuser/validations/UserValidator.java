package com.ead.authuser.validations;

import com.ead.authuser.dto.UserRecordDto;
import com.ead.authuser.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

@Component
public class UserValidator implements Validator {

    private Logger logger = LoggerFactory.getLogger(UserValidator.class);

    private final Validator validator;
    private final UserService userService;

    public UserValidator(
            UserService userService,
            @Qualifier("defaultValidator")
            Validator validator
    ) {
        this.userService = userService;
        this.validator = validator;
    }

    @Override
    public boolean supports(Class<?> clazz) {
        return false;
    }

    @Override
    public void validate(Object o, Errors errors) {
        UserRecordDto userRecordDto = (UserRecordDto) o;
        validator.validate(userRecordDto, errors);
        if (!errors.hasErrors()) {
            validateUserName(userRecordDto, errors);
            validateEmail(userRecordDto, errors);
        }
    }

    private void validateUserName(UserRecordDto userRecordDto, Errors errors) {
        if(userService.existsByUserName(userRecordDto.username())){
            errors.rejectValue("username", "usernameConflict", "Error: Username is Already Taken!");
            logger.error("Error validation username: {}", userRecordDto.username());
        }
    }

    private void validateEmail(UserRecordDto userRecordDto, Errors errors) {
        if(userService.existsByEmail(userRecordDto.email())){
            errors.rejectValue("email", "emailConflict", "Error: Email is Already Taken!");
            logger.error("Error validation email: {}", userRecordDto.email());
        }
    }

}
