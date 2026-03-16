package com.ead.authuser.controller;

import com.ead.authuser.clients.CourseClient;
import com.ead.authuser.clients.dto.response.ResponsePageCourseDto;
import com.ead.authuser.configs.security.AuthenticationCurrentUserService;
import com.ead.authuser.configs.security.UserDetailsImpl;
import com.ead.authuser.dto.CourseRecordDto;
import com.ead.authuser.exception.dto.ApiErrorResponse;
import com.ead.authuser.service.UserService;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

import static com.ead.authuser.clients.dto.response.ResponsePageCourseDto.fromPage;
import static io.swagger.v3.oas.annotations.enums.ParameterIn.*;
import static org.springframework.http.HttpStatus.OK;
import static org.springframework.http.ResponseEntity.status;

@RestController
@Tag(
        name = "UserCourseController",
        description = "User course enrollment and listing endpoints. " +
                "Allows retrieving courses that a user is enrolled in or subscribed to. " +
                "Students can only access their own courses unless they have ADMIN role."
)
@SecurityRequirement(name = "Bearer Authentication")
public class UserCourseController {

    private final UserService userService;
    private final CourseClient courseClient;
    private final AuthenticationCurrentUserService authenticationCurrentUserService;

    public UserCourseController(
            UserService userService,
            CourseClient courseClient,
            AuthenticationCurrentUserService authenticationCurrentUserService) {
        this.userService = userService;
        this.courseClient = courseClient;
        this.authenticationCurrentUserService = authenticationCurrentUserService;
    }

    @Operation(
            summary = "Retrieve all courses for a user",
            description = "Fetches a paginated list of all courses that a user is enrolled in or subscribed to. " +
                    "Returns detailed information including course name, description, enrollment status, and creation dates. " +
                    "Supports pagination and sorting for better performance. " +
                    "Users can only view their own courses unless they have ADMIN role, in which case they can view any user's courses. " +
                    "This operation communicates with the Course microservice to retrieve course information."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "User courses retrieved successfully with pagination metadata.",
                    content = @Content(
                            schema = @Schema(implementation = ResponsePageCourseDto.class),
                            examples = @ExampleObject(
                                    name = "Successful course list",
                                    value = """
                                        {
                                          "content": [
                                            {
                                              "courseId": "550e8400-e29b-41d4-a716-446655440000",
                                              "courseName": "Advanced Java Programming",
                                              "courseDescription": "Master Java programming with advanced techniques",
                                              "enrollmentStatus": "ACTIVE",
                                              "creationDate": "2024-01-15T10:30:00Z"
                                            },
                                            {
                                              "courseId": "660e8400-e29b-41d4-a716-446655440001",
                                              "courseName": "Spring Boot Development",
                                              "courseDescription": "Build scalable applications with Spring Boot",
                                              "enrollmentStatus": "ACTIVE",
                                              "creationDate": "2024-02-20T14:15:00Z"
                                            }
                                          ],
                                          "pageable": {
                                            "pageNumber": 0,
                                            "pageSize": 20,
                                            "totalPages": 1,
                                            "totalElements": 2
                                          }
                                        }
                                        """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request parameters. Invalid page number, size, or sorting parameters.",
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
                                    ),
                                    @ExampleObject(
                                            name = "Invalid sort parameter",
                                            value = """
                                                {
                                                  "type": "https://ead-platform.com/problems/validation-error",
                                                  "status": 400,
                                                  "title": "Invalid request data",
                                                  "errors": [
                                                    {
                                                      "detail": "Invalid sort field. Allowed fields: courseId, courseName, creationDate",
                                                      "fieldError": "sort",
                                                      "fieldErrorValue": "invalidField,asc"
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
                            examples = @ExampleObject(
                                    value = """
                                        {
                                          "type": "https://ead-platform.com/problems/unauthorized",
                                          "status": 401,
                                          "title": "Missing or invalid authentication",
                                          "detail": "Valid JWT token is required in the Authorization header"
                                        }
                                        """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Forbidden. User does not have permission to view these courses. " +
                            "Standard users can only view their own courses. ADMIN users can view any user's courses.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = @ExampleObject(
                                    value = """
                                        {
                                          "type": "https://ead-platform.com/problems/forbidden",
                                          "status": 403,
                                          "title": "Access denied",
                                          "detail": "You can only view your own courses unless you have ADMIN role"
                                        }
                                        """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found. No user exists with the provided userId.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = @ExampleObject(
                                    value = """
                                        {
                                          "type": "https://ead-platform.com/problems/not-found",
                                          "status": 404,
                                          "title": "User not found",
                                          "detail": "No user found with ID: 28a0cf7e-9f79-49a5-9673-951ddcccebb5"
                                        }
                                        """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error. An unexpected error occurred or communication with Course microservice failed.",
                    content = @Content(
                            schema = @Schema(implementation = ApiErrorResponse.class),
                            examples = @ExampleObject(
                                    value = """
                                        {
                                          "type": "https://ead-platform.com/problems/internal-server-error",
                                          "status": 500,
                                          "title": "An internal server error occurred",
                                          "detail": "Failed to retrieve courses. Please try again later."
                                        }
                                        """
                            )
                    )
            )
    })
    @Parameters({
            @Parameter(
                    in = HEADER,
                    name = "Authorization",
                    description = "Bearer JWT authentication token. Required to authorize access to this endpoint.",
                    required = true,
                    examples = {
                            @ExampleObject(
                                    name = "Bearer Token",
                                    value = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIyOGEwY2Y3ZS05Zjc5LTQ5YTUtOTY3My05NTFkZGNjY2ViYjUiLCJpYXQiOjE3MTA0MjM2NDAsImV4cCI6MTcxMDUxMDA0MH0.xR1jN8sK9pL2mQ4tV5wX7yZ3aB6cP9eF4gH2iJ5kL7m"
                            )
                    }
            ),
            @Parameter(
                    in = PATH,
                    name = "userId",
                    description = "Unique UUID identifier of the user whose courses will be retrieved. " +
                            "Standard users can only retrieve their own courses. " +
                            "ADMIN users can retrieve any user's courses.",
                    required = true,
                    examples = {
                            @ExampleObject(name = "Valid UUID", value = "28a0cf7e-9f79-49a5-9673-951ddcccebb5")
                    }
            ),
            @Parameter(
                    in = QUERY,
                    name = "page",
                    description = "Zero-based page number for pagination. First page is 0, second is 1, etc. Default: 0",
                    required = false,
                    examples = {
                            @ExampleObject(name = "First page", value = "0"),
                            @ExampleObject(name = "Second page", value = "1"),
                            @ExampleObject(name = "Third page", value = "2")
                    }
            ),
            @Parameter(
                    in = QUERY,
                    name = "size",
                    description = "Number of courses to return per page. Default: 20, Maximum: 100",
                    required = false,
                    examples = {
                            @ExampleObject(name = "10 courses per page", value = "10"),
                            @ExampleObject(name = "20 courses per page", value = "20"),
                            @ExampleObject(name = "50 courses per page", value = "50")
                    }
            ),
            @Parameter(
                    in = QUERY,
                    name = "sort",
                    description = "Sort order and field in format: 'fieldName,direction'. " +
                            "Available fields: courseId, courseName, creationDate. " +
                            "Directions: asc (ascending), desc (descending). " +
                            "Example: courseName,asc or creationDate,desc",
                    required = false,
                    examples = {
                            @ExampleObject(name = "Newest courses first", value = "creationDate,desc"),
                            @ExampleObject(name = "Oldest courses first", value = "creationDate,asc"),
                            @ExampleObject(name = "Alphabetical by name", value = "courseName,asc")
                    }
            )
    })
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    @GetMapping("users/{userId}/courses")
    public ResponseEntity<ResponsePageCourseDto> getAllCoursesByUser(
            @Parameter(hidden = true)
            @PageableDefault(sort = "courseId", direction = Sort.Direction.ASC) Pageable pageable,
            @PathVariable("userId") UUID userId,
            @RequestHeader("Authorization") String token
    ) {
        UserDetailsImpl userDetails = authenticationCurrentUserService.getCurrentUser();
        SimpleGrantedAuthority roleAdmin = new SimpleGrantedAuthority("ROLE_ADMIN");
        if (userDetails.getUserId().equals(userId) || userDetails.getAuthorities().contains(roleAdmin)) {
            userService.findbyId(userId);
            Page<CourseRecordDto> allCoursesByUser = courseClient.getAllCoursesByUser(userId, pageable, token);
            return status(OK).body(fromPage(allCoursesByUser));
        } else {
            throw new AccessDeniedException("Forbidden");
        }
    }

}