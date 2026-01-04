package com.ead.authuser.controller;

import com.ead.authuser.configs.security.JwtProvider;
import com.ead.authuser.dto.*;
import com.ead.authuser.exception.ErrorRecordResponse;
import com.ead.authuser.service.UserService;
import com.ead.authuser.validations.UserValidator;
import com.fasterxml.jackson.annotation.JsonView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.Errors;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.HttpStatus.*;
import static org.springframework.http.ResponseEntity.status;

@RestController
@RequestMapping("/auth")
@Tag(name = "AuthenticationController")
public class AuthenticationController {

    private final Logger logger = LoggerFactory.getLogger(AuthenticationController.class);

    private final UserService userService;
    private final UserValidator userValidator;
    private final JwtProvider jwtProvider;
    private final AuthenticationManager authenticationManager;

    public AuthenticationController(
            UserService userService,
            UserValidator userValidator,
            JwtProvider jwtProvider,
            AuthenticationManager authenticationManager
    ) {
        this.userService = userService;
        this.userValidator = userValidator;
        this.jwtProvider = jwtProvider;
        this.authenticationManager = authenticationManager;
    }

    @Operation(
            summary = "Salvar dados de um novo usuário",
            description = "End point responsável por salva dados de um novo usuário",
            tags = {"AuthenticationController"}
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Retorna os dados de um novo usuário salvo",
                    content = @Content(
                            schema = @Schema(implementation = UserRecordDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = """
                            Dados inválidos na requisição
                            - Cadastro com email já existente na base de dados
                            - Cadastro com username já existente na base de dados
                            """,
                    content = @Content(
                            array = @ArraySchema(
                                    schema = @Schema(implementation = ErrorRecordResponse.class)
                            ),
                            examples = {
                                    @ExampleObject(
                                        value = """
                                                [
                                                    {
                                                        "codes": [
                                                            "usernameConflict.userRecordDto.username",
                                                            "usernameConflict.username",
                                                            "usernameConflict.java.lang.String",
                                                            "usernameConflict"
                                                        ],
                                                        "arguments": null,
                                                        "defaultMessage": "Error: Username is Already Taken!",
                                                        "objectName": "userRecordDto",
                                                        "field": "username",
                                                        "rejectedValue": "ronaldomelo",
                                                        "bindingFailure": false,
                                                        "code": "usernameConflict"
                                                    },
                                                    {
                                                        "codes": [
                                                            "emailConflict.userRecordDto.email",
                                                            "emailConflict.email",
                                                            "emailConflict.java.lang.String",
                                                            "emailConflict"
                                                        ],
                                                        "arguments": null,
                                                        "defaultMessage": "Error: Email is Already Taken!",
                                                        "objectName": "userRecordDto",
                                                        "field": "email",
                                                        "rejectedValue": "ronaldo@pereiramelo.com",
                                                        "bindingFailure": false,
                                                        "code": "emailConflict"
                                                    }
                                                ]
                                                """
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do sistema",
                    content = @Content(
                            array = @ArraySchema(
                                    schema = @Schema(implementation = ErrorRecordResponse.class)
                            )
                    )
            )
    })
    @PostMapping("/signup")
    public ResponseEntity<Object> registerUser(
            @RequestBody
            @Validated(UserRecordDto.UserView.RegistrationPost.class)
            @JsonView(UserRecordDto.UserView.RegistrationPost.class)
            UserRecordDto userRecordDto,
            Errors errors
    ) {
        userValidator.validate(userRecordDto, errors);
        logger.debug("Init - Post /signup - {} ", userRecordDto);
        if (errors.hasErrors()) {
            return status(BAD_REQUEST).body(errors.getAllErrors());
        }

        logger.debug("end - Post /signup - {} ", userRecordDto);
        return status(CREATED).body(userService.registerUser(userRecordDto));
    }

    @Operation(
            summary = "Obter token de autorização",
            description = """
                    Fornece um token válido para acessar os recursos da API disponíveis conforme o perfil de usuário
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Retorna um token válido para acesso de recursos da API",
                    content = @Content(
                            schema = @Schema(implementation = JwtRecordDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = """
                            Dados inválidos na requisição
                            - ocorre se os campos 'username' e 'password' estiverem vazios.
                            """
                            ,
                    content = @Content(
                            schema = @Schema(implementation = ErrorRecordResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuário não encontrado",
                    content = @Content(
                            schema = @Schema(implementation = ErrorRecordResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do sistema",
                    content = @Content(
                            schema = @Schema(implementation = ErrorRecordResponse.class)
                    )
            )
    })
    @PostMapping("/login")
    public ResponseEntity<JwtRecordDto> authenticateUser(@RequestBody @Valid LoginRecordDto loginRecordDto) {
        logger.info("init POST /auth/login");
        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(
                loginRecordDto.username(),
                loginRecordDto.password()
        );
        Authentication authentication = authenticationManager.authenticate(usernamePasswordAuthenticationToken);
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtProvider.generateJwt(authentication);
        JwtRecordDto jsonWebToken = new JwtRecordDto(jwt);
        ResponseEntity<JwtRecordDto> response = status(CREATED).body(jsonWebToken);
        logger.info("end POST /auth/login");
        return response;
    }

    @Operation(
            summary = "Salvar dados de um novo usuário tipo ADMIN",
            description = "End point responsável por salva dados de um novo usuário tipo ADMIN",
            tags = {"AuthenticationController"}
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Retorna os dados de um novo usuário ADMIN salvo",
                    content = @Content(
                            schema = @Schema(implementation = UserRecordDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = """
                            Dados inválidos na requisição
                            - Cadastro com email já existente na base de dados
                            - Cadastro com username já existente na base de dados
                            """,
                    content = @Content(
                            array = @ArraySchema(
                                    schema = @Schema(implementation = ErrorRecordResponse.class)
                            ),
                            examples = {
                                    @ExampleObject(
                                            value = """
                                                [
                                                    {
                                                        "codes": [
                                                            "usernameConflict.userRecordDto.username",
                                                            "usernameConflict.username",
                                                            "usernameConflict.java.lang.String",
                                                            "usernameConflict"
                                                        ],
                                                        "arguments": null,
                                                        "defaultMessage": "Error: Username is Already Taken!",
                                                        "objectName": "userRecordDto",
                                                        "field": "username",
                                                        "rejectedValue": "ronaldomelo",
                                                        "bindingFailure": false,
                                                        "code": "usernameConflict"
                                                    },
                                                    {
                                                        "codes": [
                                                            "emailConflict.userRecordDto.email",
                                                            "emailConflict.email",
                                                            "emailConflict.java.lang.String",
                                                            "emailConflict"
                                                        ],
                                                        "arguments": null,
                                                        "defaultMessage": "Error: Email is Already Taken!",
                                                        "objectName": "userRecordDto",
                                                        "field": "email",
                                                        "rejectedValue": "ronaldo@pereiramelo.com",
                                                        "bindingFailure": false,
                                                        "code": "emailConflict"
                                                    }
                                                ]
                                                """
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do sistema",
                    content = @Content(
                            array = @ArraySchema(
                                    schema = @Schema(implementation = ErrorRecordResponse.class)
                            )
                    )
            )
    })
    @PostMapping("/signup/admin/user")
    public ResponseEntity<Object> registerAdminUser(
            @RequestBody
            @Validated(UserRecordDto.UserView.RegistrationPost.class)
            @JsonView(UserRecordDto.UserView.RegistrationPost.class)
            UserRecordDto userRecordDto,
            Errors errors
    ) {
        userValidator.validate(userRecordDto, errors);
        if (errors.hasErrors()) {
            return status(BAD_REQUEST).body(errors.getAllErrors());
        }
        return status(CREATED).body(userService.registerUserAdmin(userRecordDto));
    }

}