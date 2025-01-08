package com.ead.authuser.controller;

import com.ead.authuser.clients.CourseClient;
import com.ead.authuser.configs.annotations.Monitored;
import com.ead.authuser.dto.CourseRecordDto;
import com.ead.authuser.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

import static org.springframework.http.HttpStatus.OK;
import static org.springframework.http.ResponseEntity.status;

@RestController
public class UserCourseController {

    private final UserService userService;
    private final CourseClient courseClient;

    public UserCourseController(
            UserService userService,
            CourseClient courseClient
    ) {
        this.userService = userService;
        this.courseClient = courseClient;
    }

    @Monitored
    @GetMapping("users/{userId}/courses")
    public ResponseEntity<Page<CourseRecordDto>> getAllCoursesByUser(
            @PageableDefault(sort = "courseId", direction = Sort.Direction.ASC) Pageable peageble,
            @PathVariable("userId") UUID userId
    ) {
        userService.findbyId(userId);
        Page<CourseRecordDto> allCoursesByUser = courseClient.getAllCoursesByUser(userId, peageble);
        return status(OK).body(allCoursesByUser);
    }

}