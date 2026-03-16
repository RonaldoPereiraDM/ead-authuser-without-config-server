package com.ead.authuser.controller;

import com.ead.authuser.configs.security.AuthenticationCurrentUserService;
import com.ead.authuser.dto.ResponsePageUserDto;
import com.ead.authuser.dto.UserRecordDto;
import com.ead.authuser.dto.response.DeleteUserResponseDTO;
import com.ead.authuser.exception.dto.ApiErrorResponse;
import com.ead.authuser.models.UserModel;
import com.ead.authuser.service.UserService;
import com.ead.authuser.specification.SpecificationTemplate;
import com.fasterxml.jackson.annotation.JsonView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.*;

import static io.swagger.v3.oas.annotations.enums.ParameterIn.*;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.OK;
import static org.springframework.http.ResponseEntity.status;

@RestController
@RequestMapping("/users")
@Tag(name = "UserController", description = "API para gerenciamento de usuários do sistema")
@SecurityRequirement(name = "Bearer Authentication")
public class UserController {

    private final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;
    private final AuthenticationCurrentUserService authenticationCurrentUserService;
    private final PasswordEncoder passwordEncoder;

    public UserController(
            UserService userService,
            AuthenticationCurrentUserService authenticationCurrentUserService,
            PasswordEncoder passwordEncoder
    ) {
        this.userService = userService;
        this.authenticationCurrentUserService = authenticationCurrentUserService;
        this.passwordEncoder = passwordEncoder;
    }

    @Operation(
            summary = "Retrieve all users with pagination",
            description = "Fetches a paginated list of all users in the system with optional filtering and sorting. " +
                    "Supports filtering by userType, userStatus, email, username, fullName, and courseId. " +
                    "Results can be sorted by various fields including creation date."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Users retrieved successfully with pagination metadata.",
                    content = @Content(
                            schema = @Schema(implementation = ResponsePageUserDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request parameters. Invalid filter or pagination parameters.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            name = "Invalid page parameter",
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/validation-error",
                                                  "status": 400,
                                                  "title": "Invalid request data",
                                                  "errors": [
                                                    {
                                                      "detail": "Page number must be greater than or equal to 0",
                                                      "fieldError": "page",
                                                      "fieldErrorValue": "-1"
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
                    description = "Unauthorized. Invalid, expired, or missing JWT token.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/unauthorized",
                                                  "status": 401,
                                                  "title": "Missing or invalid authentication",
                                                  "detail": "Valid JWT token is required in the Authorization header"
                                                }
                                                """
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Forbidden. User does not have required USER role or higher.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/forbidden",
                                                  "status": 403,
                                                  "title": "Insufficient permissions",
                                                  "detail": "USER role or higher is required to access this resource"
                                                }
                                                """
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error. An unexpected error occurred.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            )
    })
    @Parameters({
            @Parameter(
                    in = HEADER,
                    name = "Authorization",
                    description = "Bearer JWT authentication token. Required to access this endpoint.",
                    required = true,
                    examples = {
                            @ExampleObject(
                                    name = "Bearer Token",
                                    value = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
                            )
                    }
            ),
            @Parameter(
                    in = QUERY,
                    name = "userType",
                    description = "Filter users by type. Allowed values: USER, STUDENT, INSTRUCTOR, ADMIN",
                    required = false,
                    examples = {
                            @ExampleObject(name = "Standard User", value = "USER"),
                            @ExampleObject(name = "Student", value = "STUDENT"),
                            @ExampleObject(name = "Instructor", value = "INSTRUCTOR"),
                            @ExampleObject(name = "Administrator", value = "ADMIN")
                    }
            ),
            @Parameter(
                    in = QUERY,
                    name = "userStatus",
                    description = "Filter users by account status. Allowed values: ACTIVE, INACTIVE, BLOCKED",
                    required = false,
                    examples = {
                            @ExampleObject(name = "Active", value = "ACTIVE"),
                            @ExampleObject(name = "Inactive", value = "INACTIVE"),
                            @ExampleObject(name = "Blocked", value = "BLOCKED")
                    }
            ),
            @Parameter(
                    in = QUERY,
                    name = "email",
                    description = "Filter users by email address or email domain. Case-insensitive.",
                    required = false,
                    examples = {
                            @ExampleObject(name = "Exact email", value = "ronaldo.melo@gmail.com"),
                            @ExampleObject(name = "Email domain", value = "@gmail.com")
                    }
            ),
            @Parameter(
                    in = QUERY,
                    name = "username",
                    description = "Filter users by username. Partial matches supported.",
                    required = false,
                    example = "ronaldo"
            ),
            @Parameter(
                    in = QUERY,
                    name = "fullName",
                    description = "Filter users by full name. Partial matches supported.",
                    required = false,
                    example = "Ronaldo Melo"
            ),
            @Parameter(
                    in = QUERY,
                    name = "courseId",
                    description = "Filter users enrolled or teaching a specific course by course UUID.",
                    required = false,
                    example = "550e8400-e29b-41d4-a716-446655440000"
            ),
            @Parameter(
                    in = QUERY,
                    name = "size",
                    description = "Number of records per page. Default: 10",
                    required = false,
                    example = "20"
            ),
            @Parameter(
                    in = QUERY,
                    name = "page",
                    description = "Zero-based page number. First page is 0, second is 1, etc.",
                    required = false,
                    examples = {
                            @ExampleObject(name = "First page", value = "0"),
                            @ExampleObject(name = "Second page", value = "1"),
                            @ExampleObject(name = "Third page", value = "2")
                    }
            ),
            @Parameter(
                    in = QUERY,
                    name = "sort",
                    description = "Sort field and direction: 'fieldName,asc' or 'fieldName,desc'. " +
                            "Common fields: creationDate, lastLogin, username, email",
                    required = false,
                    examples = {
                            @ExampleObject(name = "Newest users first", value = "creationDate,desc"),
                            @ExampleObject(name = "Oldest users first", value = "creationDate,asc"),
                            @ExampleObject(name = "Alphabetical by username", value = "username,asc")
                    }
            )
    })
    @PreAuthorize("hasAnyRole('USER')")
    @GetMapping
    public ResponseEntity<ResponsePageUserDto> getAllUsers(
            @Parameter(hidden = true) SpecificationTemplate.UserSpec spec,
            @Parameter(hidden = true) Pageable pageable,
            Authentication authentication
    ) {
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        logger.info("Authentication {}", userDetails.getUsername());

        Page<UserModel> userModelPage = userService.findAll(spec, pageable);
        ResponsePageUserDto responsePageUserDto = null;

        if (!userModelPage.isEmpty()) {
            responsePageUserDto = new ResponsePageUserDto(userModelPage);
        }

        return status(OK).body(responsePageUserDto);
    }

    @Operation(
            summary = "Retrieve user by ID",
            description = "Fetches detailed information about a specific user. " +
                    "Users can only access their own data unless they have INSTRUCTOR or ADMIN role."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "User found and returned successfully.",
                    content = @Content(
                            schema = @Schema(implementation = UserModel.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid user ID format. Must be a valid UUID.",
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
                                                      "detail": "User ID must be a valid UUID format",
                                                      "fieldError": "userId",
                                                      "fieldErrorValue": "invalid-id"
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
                    description = "Unauthorized. Invalid, expired, or missing JWT token.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Forbidden. User attempting to access another user's data without proper authorization.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/forbidden",
                                                  "status": 403,
                                                  "title": "Access denied",
                                                  "detail": "You can only access your own user profile unless you have INSTRUCTOR or ADMIN role"
                                                }
                                                """
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found. No user exists with the provided ID.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/not-found",
                                                  "status": 404,
                                                  "title": "User not found",
                                                  "detail": "No user found with ID: e2182fd0-ad47-494e-b247-04fa842b1218"
                                                }
                                                """
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error. An unexpected error occurred.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            )
    })
    @Parameters({
            @Parameter(
                    in = HEADER,
                    name = "Authorization",
                    description = "Bearer JWT authentication token.",
                    required = true,
                    examples = {
                            @ExampleObject(
                                    name = "Bearer Token",
                                    value = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
                            )
                    }
            ),
            @Parameter(
                    in = PATH,
                    name = "userId",
                    description = "Unique UUID identifier of the user to retrieve.",
                    required = true,
                    examples = {
                            @ExampleObject(name = "Valid UUID", value = "e2182fd0-ad47-494e-b247-04fa842b1218")
                    }
            )
    })
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    @GetMapping("/{userId}")
    public ResponseEntity<UserModel> getOneUser(@PathVariable("userId") UUID userId) {
        UUID userId1 = authenticationCurrentUserService.getCurrentUser().getUserId();
        if(userId.equals(userId1)) {
            Optional<UserModel> userModel = userService.findbyId(userId);
            return status(OK).body(userModel.get());
        } else {
            throw new AccessDeniedException("Forbidden");
        }
    }

    @Operation(
            summary = "Delete user account",
            description = "Permanently removes a user from the system and deletes all associated data. " +
                    "The deletion is propagated asynchronously to related microservices to maintain consistency. " +
                    "Only ADMIN users or the account owner can delete a user. " +
                    "This operation is irreversible."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "User successfully deleted. Returns confirmation message.",
                    content = @Content(
                            schema = @Schema(implementation = DeleteUserResponseDTO.class),
                            examples = {
                                    @ExampleObject(
                                            value = """
                                                {
                                                  "message": "User deleted successfully."
                                                }
                                                """
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request. Invalid user ID format or system constraint violation.",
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
                                                      "detail": "User ID must be a valid UUID format",
                                                      "fieldError": "userId",
                                                      "fieldErrorValue": "invalid-id"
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
                    description = "Unauthorized. Invalid, expired, or missing JWT token.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/unauthorized",
                                                  "status": 401,
                                                  "title": "Missing or invalid authentication",
                                                  "detail": "Valid JWT token is required"
                                                }
                                                """
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Forbidden. User does not have permission to delete this account. " +
                            "Only ADMIN users or the account owner can delete a user.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/forbidden",
                                                  "status": 403,
                                                  "title": "Insufficient permissions",
                                                  "detail": "Only administrators or the account owner can delete this user"
                                                }
                                                """
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found. No user exists with the provided ID.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/not-found",
                                                  "status": 404,
                                                  "title": "User not found",
                                                  "detail": "No user found with ID: e2182fd0-ad47-494e-b247-04fa842b1218"
                                                }
                                                """
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error. Failed to delete user.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            )
    })
    @Parameters({
            @Parameter(
                    in = HEADER,
                    name = "token",
                    description = "Bearer JWT authentication token.",
                    required = true,
                    examples = {
                            @ExampleObject(
                                    name = "Bearer Token",
                                    value = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
                            )
                    }
            ),
            @Parameter(
                    in = PATH,
                    name = "userId",
                    description = "UUID identifier of the user to delete.",
                    required = true,
                    examples = {
                            @ExampleObject(name = "Valid UUID", value = "e2182fd0-ad47-494e-b247-04fa842b1218")
                    }
            )
    })
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @DeleteMapping("/{userId}")
    public ResponseEntity<DeleteUserResponseDTO> deleteUser(@PathVariable("userId") UUID userId) {
        logger.info("init deleteUser {}", userId);
        UUID currentUserId = authenticationCurrentUserService.getCurrentUser().getUserId();
        boolean pathRequestUserIdIsNotTheSameTheCurrentUserID = !userId.equals(currentUserId);
        SimpleGrantedAuthority roleAdmin = new SimpleGrantedAuthority("ROLE_ADMIN");
        SimpleGrantedAuthority roleUser = new SimpleGrantedAuthority("ROLE_USER");
        boolean isNotAdminOrUser = authenticationCurrentUserService.getCurrentUser().getAuthorities()
                .stream()
                .noneMatch(auth -> auth.equals(roleAdmin) || auth.equals(roleUser));
        boolean isUser = authenticationCurrentUserService.getCurrentUser().getAuthorities()
                .stream()
                .anyMatch(auth -> auth.equals(roleUser));
        if(pathRequestUserIdIsNotTheSameTheCurrentUserID && isUser || isNotAdminOrUser) {
            logger.info("init deleteUser {}", userId);
            throw new AccessDeniedException("Forbidden");
        }

        userService.delete(userService.findbyId(userId).get());
        DeleteUserResponseDTO deleteUserResponseDTO = new DeleteUserResponseDTO("User deleted successfully.");
        logger.info("end deleteUser");
        return status(OK).body(deleteUserResponseDTO);
    }

    @Operation(
            summary = "Update user profile",
            description = "Updates user profile information such as full name and phone number. " +
                    "Users can only update their own profile. ADMIN users can update any user's profile. " +
                    "Only the fields provided in the request body will be updated."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "User profile successfully updated. Returns updated user data.",
                    content = @Content(
                            schema = @Schema(implementation = UserModel.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data. Invalid UUID format or validation errors in profile data.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            name = "Invalid full name",
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/validation-error",
                                                  "status": 400,
                                                  "title": "Invalid request data",
                                                  "errors": [
                                                    {
                                                      "detail": "Full name cannot be blank",
                                                      "fieldError": "fullName",
                                                      "fieldErrorValue": ""
                                                    }
                                                  ]
                                                }
                                                """
                                    ),
                                    @ExampleObject(
                                            name = "Invalid phone format",
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/validation-error",
                                                  "status": 400,
                                                  "title": "Invalid request data",
                                                  "errors": [
                                                    {
                                                      "detail": "Phone number must be in a valid format",
                                                      "fieldError": "phoneNumber",
                                                      "fieldErrorValue": "invalid"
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
                    description = "Unauthorized. Invalid, expired, or missing JWT token.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Forbidden. User attempting to update another user's profile without ADMIN role.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/forbidden",
                                                  "status": 403,
                                                  "title": "Insufficient permissions",
                                                  "detail": "You can only update your own profile unless you have ADMIN role"
                                                }
                                                """
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found. No user exists with the provided ID.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error. Failed to update user profile.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            )
    })
    @Parameters({
            @Parameter(
                    in = HEADER,
                    name = "token",
                    description = "Bearer JWT authentication token.",
                    required = true,
                    examples = {
                            @ExampleObject(
                                    name = "Bearer Token",
                                    value = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
                            )
                    }
            ),
            @Parameter(
                    in = PATH,
                    name = "userId",
                    description = "UUID identifier of the user to update.",
                    required = true,
                    examples = {
                            @ExampleObject(name = "Valid UUID", value = "e2182fd0-ad47-494e-b247-04fa842b1218")
                    }
            )
    })
    @PutMapping("/{userId}")
    public ResponseEntity<Object> updateUser(
            @PathVariable("userId") UUID userId,
            @RequestBody
            @Validated(UserRecordDto.UserView.UserPut.class)
            @JsonView(UserRecordDto.UserView.UserPut.class)
            UserRecordDto userRecordDto
    ) {
        UUID currentUserId = authenticationCurrentUserService.getCurrentUser().getUserId();
        boolean isAdmin = authenticationCurrentUserService.getCurrentUser().getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
        if(!userId.equals(currentUserId) || !isAdmin) {
            throw new AccessDeniedException("Forbidden");
        }
        logger.debug("UPDATE updateUser userId received {} ", userId);
        UserModel userModel = userService.updateUser(userRecordDto, userService.findbyId(userId).get());
        logger.info("UPDATED updateUser userId received {} ", userId);
        return status(OK).body(userModel);
    }

    @Operation(
            summary = "Update user password",
            description = "Changes the user's password by validating the current password first. " +
                    "The current password must be correct before a new password can be set. " +
                    "The new password must meet the system's security requirements. " +
                    "Users can only change their own password unless they are ADMIN."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Password successfully updated.",
                    content = @Content(
                            schema = @Schema(example = "{ \"message\": \"Password updated successfully\" }")
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data. New password does not meet security requirements.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            name = "Password too short",
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/validation-error",
                                                  "status": 400,
                                                  "title": "Invalid request data",
                                                  "errors": [
                                                    {
                                                      "detail": "Password must be between 4 and 20 characters",
                                                      "fieldError": "newPassword",
                                                      "fieldErrorValue": "ab1"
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
                    description = "Unauthorized. Invalid, expired, or missing JWT token.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Forbidden. User attempting to change another user's password without ADMIN role.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/forbidden",
                                                  "status": 403,
                                                  "title": "Insufficient permissions",
                                                  "detail": "You can only change your own password unless you have ADMIN role"
                                                }
                                                """
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found. No user exists with the provided ID.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Conflict. Current password is incorrect.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/conflict",
                                                  "status": 409,
                                                  "title": "Invalid current password",
                                                  "detail": "The current password provided does not match. Please verify and try again."
                                                }
                                                """
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error. Failed to update password.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            )
    })
    @Parameters({
            @Parameter(
                    in = HEADER,
                    name = "token",
                    description = "Bearer JWT authentication token.",
                    required = true,
                    examples = {
                            @ExampleObject(
                                    name = "Bearer Token",
                                    value = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
                            )
                    }
            ),
            @Parameter(
                    in = PATH,
                    name = "userId",
                    description = "UUID identifier of the user whose password will be updated.",
                    required = true,
                    examples = {
                            @ExampleObject(name = "Valid UUID", value = "e2182fd0-ad47-494e-b247-04fa842b1218")
                    }
            )
    })
    @PutMapping("/{userId}/password")
    public ResponseEntity<Object> updatePassword(
            @PathVariable("userId") UUID userId,
            @RequestBody
            @Validated(UserRecordDto.UserView.PasswordPut.class)
            @JsonView(UserRecordDto.UserView.PasswordPut.class)
            UserRecordDto userRecordDto
    ) {
        UUID currentUserId = authenticationCurrentUserService.getCurrentUser().getUserId();
        boolean isAdmin = authenticationCurrentUserService.getCurrentUser().getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));

        if(!userId.equals(currentUserId) || !isAdmin) {
            throw new AccessDeniedException("Forbidden");
        }

        logger.debug("UPDATE passwordUser userId received {} ", userId);
        Optional<UserModel> userModelOp = userService.findbyId(userId);

        if (!passwordEncoder.matches(userRecordDto.oldPassword(), userModelOp.get().getPassword())) {
            logger.warn("Mismatched old password! userdId {}", userId);
            return status(CONFLICT).body("Error: Mismatched old password!");
        }
        userService.updatePassword(userRecordDto, userModelOp.get());
        logger.info("UPDATED passwordUser userId received {} ", userId);
        return ResponseEntity.status(OK).body("Password updated sucessfully.");
    }

    @Operation(
            summary = "Update user profile image",
            description = "Updates the user's profile image by providing a valid image URL. " +
                    "The image URL must be accessible and in a valid image format. " +
                    "Users can only update their own image unless they are ADMIN. " +
                    "Returns the complete updated user object."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Profile image successfully updated. Returns updated user data.",
                    content = @Content(
                            schema = @Schema(implementation = UserModel.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data. Invalid image URL or malformed request.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            name = "Invalid image URL",
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/validation-error",
                                                  "status": 400,
                                                  "title": "Invalid request data",
                                                  "errors": [
                                                    {
                                                      "detail": "Image URL must be a valid HTTP or HTTPS URL",
                                                      "fieldError": "profileImageUrl",
                                                      "fieldErrorValue": "invalid-url"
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
                    description = "Unauthorized. Invalid, expired, or missing JWT token.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Forbidden. User attempting to update another user's image without ADMIN role.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/forbidden",
                                                  "status": 403,
                                                  "title": "Insufficient permissions",
                                                  "detail": "You can only update your own profile image unless you have ADMIN role"
                                                }
                                                """
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found. No user exists with the provided ID.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            ),

            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error. Failed to update profile image.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class)
                    )
            )
    })
    @Parameters({
            @Parameter(
                    in = HEADER,
                    name = "token",
                    description = "Bearer JWT authentication token.",
                    required = true,
                    examples = {
                            @ExampleObject(
                                    name = "Bearer Token",
                                    value = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
                            )
                    }
            ),
            @Parameter(
                    in = PATH,
                    name = "userId",
                    description = "UUID identifier of the user whose image will be updated.",
                    required = true,
                    examples = {
                            @ExampleObject(name = "Valid UUID", value = "e2182fd0-ad47-494e-b247-04fa842b1218")
                    }
            )
    })
    @PutMapping("/{userId}/image")
    public ResponseEntity<Object> updateImage(
            @PathVariable("userId") UUID userId,
            @RequestBody
            @Validated(UserRecordDto.UserView.ImagePut.class)
            @JsonView(UserRecordDto.UserView.ImagePut.class)
            UserRecordDto userRecordDto
    ) {

        UUID currentUserId = authenticationCurrentUserService.getCurrentUser().getUserId();
        boolean isAdmin = authenticationCurrentUserService.getCurrentUser()
                .getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
        if(!userId.equals(currentUserId) || !isAdmin) {
            throw new AccessDeniedException("Forbidden");
        }

        logger.debug("UPDATE imageUser userRecordDto received {} ", userRecordDto);
        Optional<UserModel> userModelOp = userService.findbyId(userId);
        UserModel userModel = userService.updateImage(userRecordDto, userModelOp.get());
        logger.info("UPDATED imagedUser userId received {} ", userId);
        return status(OK).body(userModel);
    }

}