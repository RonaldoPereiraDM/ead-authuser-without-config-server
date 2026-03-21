package com.ead.authuser.controller;

import com.ead.authuser.dto.InstructorRecordDto;
import com.ead.authuser.exception.dto.ApiErrorResponse;
import com.ead.authuser.models.UserModel;
import com.ead.authuser.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.HttpStatus.OK;
import static org.springframework.http.ResponseEntity.status;


@RestController
@RequestMapping("/instructors")
@Tag(
        name = "Instructors",
        description = "Instructor management endpoints. " +
                "Handles registration and subscription of instructors to courses. " +
                "Requires ADMIN role for all operations."
)
@SecurityRequirement(name = "Bearer Authentication")
public class InstructorController {

    private final Logger logger = LoggerFactory.getLogger(InstructorController.class);
    private final UserService userService;

    public InstructorController(UserService userService) {
        this.userService = userService;
    }

    @Operation(
            summary = "Register an instructor subscription",
            description = "Converts an existing user account to an instructor account and enables them to create and manage courses. " +
                    "This operation is restricted to users with ADMIN role. " +
                    "The user must exist in the system before invoking this endpoint."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Instructor subscription successfully registered. Returns the updated user data with instructor role.",
                    content = @Content(
                            schema = @Schema(implementation = UserModel.class),
                            examples = {
                                    @ExampleObject(
                                            name = "Instructor subscription successful",
                                            value = """
                                                {
                                                  "userId": "550e8400-e29b-41d4-a716-446655440000",
                                                  "username": "john_instructor",
                                                  "email": "john@example.com",
                                                  "fullName": "John Smith",
                                                  "userStatus": "ACTIVE",
                                                  "userType": "INSTRUCTOR",
                                                  "cpf": "123.456.789-00",
                                                  "phoneNumber": "(11) 98765-4321",
                                                  "profileImageUrl": "https://...",
                                                  "createdAt": "2024-03-14T10:30:00Z",
                                                  "lastLoginAt": "2024-03-14T14:25:00Z"
                                                }
                                                """
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data. Common scenarios: " +
                            "userId is missing or in invalid format, user is already an instructor.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            name = "Invalid or missing userId",
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/validation-error",
                                                  "status": 400,
                                                  "title": "Invalid request data",
                                                  "errors": [
                                                    {
                                                      "detail": "User ID is required and must be a valid UUID",
                                                      "fieldError": "userId",
                                                      "fieldErrorValue": ""
                                                    }
                                                  ]
                                                }
                                                """
                                    ),
                                    @ExampleObject(
                                            name = "User already instructor",
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/conflict",
                                                  "status": 400,
                                                  "title": "Invalid operation",
                                                  "detail": "The specified user is already registered as an instructor"
                                                }
                                                """
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized. The JWT token is invalid, expired, or missing from the request.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/unauthorized",
                                                  "status": 401,
                                                  "title": "Missing or invalid authentication",
                                                  "detail": "Valid JWT token is required. Please provide a valid token in the Authorization header."
                                                }
                                                """
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Forbidden. The authenticated user does not have the ADMIN role required to perform this operation.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/forbidden",
                                                  "status": 403,
                                                  "title": "Insufficient permissions",
                                                  "detail": "Only administrators can register instructors. Your user account does not have the required ADMIN role."
                                                }
                                                """
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found. The provided userId does not exist in the system.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/not-found",
                                                  "status": 404,
                                                  "title": "User not found",
                                                  "detail": "No user found with the provided userId: 550e8400-e29b-41d4-a716-446655440000"
                                                }
                                                """
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error. An unexpected error occurred during instructor subscription registration.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/internal-server-error",
                                                  "status": 500,
                                                  "title": "An internal server error occurred",
                                                  "detail": "An unexpected error happened while processing the instructor subscription. Please try again later."
                                                }
                                                """
                                    )
                            }
                    )
            )
    })
    @PreAuthorize("hasAnyRole('ADMIN')")
    @PostMapping("/subscription")
    public ResponseEntity<UserModel> saveSubscriptionInstructor(
            @RequestBody @Valid InstructorRecordDto instructorRecordDto
    ) {
        logger.info("Init InstructorController.saveSubscriptionInstructor");
        UserModel userModel = userService.findbyId(instructorRecordDto.userId()).get();
        userModel = userService.registerInstructor(userModel);
        ResponseEntity<UserModel> body = status(OK).body(userModel);
        logger.info("Finish InstructorController.saveSubscriptionInstructor");
        return body;
    }
}
