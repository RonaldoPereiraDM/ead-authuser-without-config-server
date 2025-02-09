package com.ead.authuser.controller;

import com.ead.authuser.clients.CourseClient;
import com.ead.authuser.configs.security.AuthenticationCurrentUserService;
import com.ead.authuser.configs.security.UserDetailsImpl;
import com.ead.authuser.dto.CourseRecordDto;
import com.ead.authuser.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

import static org.springframework.http.HttpStatus.OK;
import static org.springframework.http.ResponseEntity.status;

@RestController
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

    @PreAuthorize("hasAnyRole('USER')")
    @GetMapping("users/{userId}/courses")
    public ResponseEntity<Page<CourseRecordDto>> getAllCoursesByUser(
            @PageableDefault(sort = "courseId", direction = Sort.Direction.ASC) Pageable peageble,
            @PathVariable("userId") UUID userId,
            @RequestHeader("Authorization") String token
    ) {
        UserDetailsImpl userDetails = authenticationCurrentUserService.getCurrentUser();
        SimpleGrantedAuthority roleInstructor = new SimpleGrantedAuthority("ROLE_ADMIN");
        if (userDetails.getUserId().equals(userId) || userDetails.getAuthorities().contains(roleInstructor)) {
            userService.findbyId(userId);
            Page<CourseRecordDto> allCoursesByUser = courseClient.getAllCoursesByUser(userId, peageble, token);
            return status(OK).body(allCoursesByUser);
        } else {
            throw new AccessDeniedException("Forbidden");
        }
    }

}