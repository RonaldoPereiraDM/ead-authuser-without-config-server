package com.ead.authuser.controller;

import com.ead.authuser.configs.annotations.Monitored;
import com.ead.authuser.dto.UserRecordDto;
import com.ead.authuser.service.UserService;
import com.ead.authuser.validations.UserValidator;
import com.fasterxml.jackson.annotation.JsonView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.OK;
import static org.springframework.http.ResponseEntity.status;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication Controller")
public class AuthenticationController {

    private final Logger logger = LoggerFactory.getLogger(AuthenticationController.class);

    private final UserService userService;
    private final UserValidator userValidator;

    public AuthenticationController(
            UserService userService,
            UserValidator userValidator
    ) {
        this.userService = userService;
        this.userValidator = userValidator;
    }

    @Operation(
            summary = "Salvar dados de um novo usuário",
            description = "End point responsável por salva dados de um novo usuário"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Retorna os dados de um novo usuário salvo",
                    content = @Content(
                            schema = @Schema(implementation = UserRecordDto.class)
                    )
            )
    })
    @Monitored
    @PostMapping("/signup")
    public ResponseEntity<Object> registerUser(
            @RequestBody
            @Validated(UserRecordDto.UserView.RegistrationPost.class)
            @JsonView(UserRecordDto.UserView.RegistrationPost.class)
            UserRecordDto userRecordDto,
            Errors errors
    ) {
        userValidator.validate(userRecordDto, errors);
        logger.debug("POST registerUser userRecordDto received {} ", userRecordDto);
        if (errors.hasErrors()) {
            return status(BAD_REQUEST).body(errors.getAllErrors());
        }

        return status(OK).body(userService.registerUser(userRecordDto));
    }

    @GetMapping("/logs")
    public String index() {
        logger.trace("TRACE");
        logger.debug("DEBUG");
        logger.info("INFO");
        logger.warn("WARN");
        logger.error("ERROR");
        return "Logginh spring boot";
    }

}