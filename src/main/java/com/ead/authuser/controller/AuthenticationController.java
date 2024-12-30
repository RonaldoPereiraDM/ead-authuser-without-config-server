package com.ead.authuser.controller;

import com.ead.authuser.configs.annotations.Monitored;
import com.ead.authuser.dto.UserRecordDto;
import com.ead.authuser.service.UserService;
import com.fasterxml.jackson.annotation.JsonView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.OK;
import static org.springframework.http.ResponseEntity.status;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {

    private Logger logger = LoggerFactory.getLogger(AuthenticationController.class);

    private final UserService userService;

    public AuthenticationController(UserService userService) {
        this.userService = userService;
    }

    @Monitored
    @PostMapping("/signup")
    public ResponseEntity<Object> registerUser(
            @RequestBody
            @Validated(UserRecordDto.UserView.RegistrationPost.class)
            @JsonView(UserRecordDto.UserView.RegistrationPost.class)
            UserRecordDto userRecordDto
    ) {
        logger.debug("POST registerUser userRecordDto received {} ", userRecordDto);
        if (userService.existsByUserName(userRecordDto.username())){
            logger.warn("Username {} is Already Taken!", userRecordDto.username());
            return status(CONFLICT).body("Error: Username is Already Taken!");
        }

        if (userService.existsByEmail(userRecordDto.email())){
            logger.warn("Email {} is Already Taken!", userRecordDto.email());
            return status(CONFLICT).body("Error: Email is Already Taken!");
        }

        return status(OK).body(userService.registerUser(userRecordDto));
    }

    @GetMapping("/logs")
    public String index(){
        logger.trace("TRACE");
        logger.debug("DEBUG");
        logger.info("INFO");
        logger.warn("WARN");
        logger.error("ERROR");
        return "Logginh spring boot";
    }

}