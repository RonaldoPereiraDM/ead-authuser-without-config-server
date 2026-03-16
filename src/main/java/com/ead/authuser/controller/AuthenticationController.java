package com.ead.authuser.controller;

import com.ead.authuser.configs.security.JwtProvider;
import com.ead.authuser.dto.*;
import com.ead.authuser.exception.dto.ApiErrorResponse;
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
            summary = "Register a new user",
            description = "Creates a new standard user account with the provided credentials. " +
                    "The username and email must be unique in the system. " +
                    "Password validation rules are enforced according to security policy."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "User successfully registered. Returns the created user data.",
                    content = @Content(
                            schema = @Schema(implementation = UserRecordDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data. Common scenarios: " +
                            "duplicate username or email, password does not meet requirements, " +
                            "missing required fields.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            name = "Username already exists",
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/conflict",
                                                  "status": 400,
                                                  "title": "Invalid user data",
                                                  "errors": [
                                                    {
                                                      "detail": "Username is already taken. Please choose a different username.",
                                                      "fieldError": "username",
                                                      "fieldErrorValue": "ronaldomelo"
                                                    }
                                                  ]
                                                }
                                                """
                                    ),
                                    @ExampleObject(
                                            name = "Email already exists",
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/conflict",
                                                  "status": 400,
                                                  "title": "Invalid user data",
                                                  "errors": [
                                                    {
                                                      "detail": "Email is already registered in the system. Please use a different email.",
                                                      "fieldError": "email",
                                                      "fieldErrorValue": "ronaldo@pereiramelo.com"
                                                    }
                                                  ]
                                                }
                                                """
                                    ),
                                    @ExampleObject(
                                            name = "Invalid password",
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/validation-error",
                                                  "status": 400,
                                                  "title": "Invalid user data",
                                                  "errors": [
                                                    {
                                                      "detail": "Password must contain at least one digit, one lowercase letter, one uppercase letter, and one special character. Minimum 4 characters, maximum 20.",
                                                      "fieldError": "password",
                                                      "fieldErrorValue": "123"
                                                    }
                                                  ]
                                                }
                                                """
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error. An unexpected error occurred during user registration.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/internal-server-error",
                                                  "status": 500,
                                                  "title": "An internal server error occurred"
                                                }
                                                """
                                    )
                            }
                    )
            )
    })
    @PostMapping("/signup")
    public ResponseEntity<Object> registerUser(
            @RequestBody
            @Validated(UserRecordDto.UserView.RegistrationPost.class)
            @JsonView(UserRecordDto.UserView.RegistrationPost.class)
            UserRecordDto userRecordDto
    ) {
        //userValidator.validate(userRecordDto, errors);
        logger.debug("Init - Post /signup - {} ", userRecordDto);


        logger.debug("end - Post /signup - {} ", userRecordDto);
        return status(CREATED).body(userService.registerUser(userRecordDto));
    }

    @Operation(
            summary = "Authenticate user and obtain JWT token",
            description = "Validates user credentials (username and password) and returns a JWT token " +
                    "that can be used to access protected resources. The token expires after a configured period."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Authentication successful. Returns a valid JWT token for API access.",
                    content = @Content(
                            schema = @Schema(implementation = JwtRecordDto.class),
                            examples = {
                                    @ExampleObject(
                                            value = """
                                                {
                                                  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJyb25hbGRvbWVsbyIsImlhdCI6MTcxMDQyMzY0MCwiZXhwIjoxNzEwNTEwMDQwfQ.xR1jN8sK9pL2mQ4tV5wX7yZ3aB6cD9eF4gH2iJ5kL7m"
                                                }
                                                """
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data. Username or password is empty or missing.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/validation-error",
                                                  "status": 400,
                                                  "title": "Invalid request data",
                                                  "errors": [
                                                    {
                                                      "detail": "Username is required",
                                                      "fieldError": "username",
                                                      "fieldErrorValue": ""
                                                    }
                                                  ]
                                                }
                                                """
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Authentication failed. Username or password is incorrect.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/unauthorized",
                                                  "status": 401,
                                                  "title": "Incorrect credentials",
                                                  "detail": "Invalid username or password"
                                                }
                                                """
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found. The provided username does not exist in the system.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/not-found",
                                                  "status": 404,
                                                  "title": "User not found",
                                                  "detail": "No user found with the provided username"
                                                }
                                                """
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error. An unexpected error occurred during authentication.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/internal-server-error",
                                                  "status": 500,
                                                  "title": "An internal server error occurred"
                                                }
                                                """
                                    )
                            }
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
            summary = "Register a new admin user",
            description = "Creates a new administrator user account with elevated permissions. " +
                    "This endpoint should be restricted to existing administrators only. " +
                    "The username and email must be unique in the system. " +
                    "Password validation rules are enforced according to security policy."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Admin user successfully registered. Returns the created admin user data.",
                    content = @Content(
                            schema = @Schema(implementation = UserRecordDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data. Common scenarios: " +
                            "duplicate username or email, password does not meet requirements, " +
                            "missing required fields, invalid email format.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            name = "Multiple validation errors",
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/validation-error",
                                                  "status": 400,
                                                  "title": "Invalid user data",
                                                  "errors": [
                                                    {
                                                      "detail": "Full name is mandatory",
                                                      "fieldError": "fullName",
                                                      "fieldErrorValue": ""
                                                    },
                                                    {
                                                      "detail": "Password must be between 4 and 20 characters",
                                                      "fieldError": "password",
                                                      "fieldErrorValue": "12"
                                                    }
                                                  ]
                                                }
                                                """
                                    ),
                                    @ExampleObject(
                                            name = "Duplicate username",
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/conflict",
                                                  "status": 400,
                                                  "title": "Invalid user data",
                                                  "errors": [
                                                    {
                                                      "detail": "Username is already taken. Please choose a different username.",
                                                      "fieldError": "username",
                                                      "fieldErrorValue": "admin_user"
                                                    }
                                                  ]
                                                }
                                                """
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Forbidden. Only existing administrators can create new admin users.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/forbidden",
                                                  "status": 403,
                                                  "title": "Access denied",
                                                  "detail": "Only administrators can create new admin users"
                                                }
                                                """
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error. An unexpected error occurred during admin user registration.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/internal-server-error",
                                                  "status": 500,
                                                  "title": "An internal server error occurred"
                                                }
                                                """
                                    )
                            }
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