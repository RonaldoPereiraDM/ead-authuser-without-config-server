package com.ead.authuser.controller;

import com.ead.authuser.clients.CourseClient;
import com.ead.authuser.configs.annotations.Monitored;
import com.ead.authuser.dto.CourseRecordDto;
import com.ead.authuser.dto.UserCourseRecordDto;
import com.ead.authuser.exception.NotFoundException;
import com.ead.authuser.models.UserCourseModel;
import com.ead.authuser.models.UserModel;
import com.ead.authuser.service.UserCourseService;
import com.ead.authuser.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

import static org.springframework.http.HttpStatus.*;
import static org.springframework.http.ResponseEntity.status;

@RestController
public class UserCourseController {

    private final UserService userService;
    private final UserCourseService userCourseService;
    private final CourseClient courseClient;

    public UserCourseController(
            UserService userService,
            UserCourseService userCourseService,
            CourseClient courseClient
        ) {
        this.userService = userService;
        this.userCourseService = userCourseService;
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

    @Monitored
    @PostMapping("users/{userId}/courses/subscription")
    public ResponseEntity<Object> savaSubscriptionUserInCourse(
            @PathVariable("userId") UUID userId,
            @RequestBody @Valid UserCourseRecordDto userCourseRecordDto
    ){
        UUID courseId = userCourseRecordDto.courseId();

        Optional<UserModel> userModelOptional = userService.findbyId(userId);
        if(userCourseService.existsByUserAndCourseId(userModelOptional.get(), courseId)){
            return status(CONFLICT).body("Error! Subscription already exists!");
        }

        UserCourseModel userCourseModelToSave = userModelOptional.get().convertToUserCourseModel(courseId);
        UserCourseModel userCourseModel = userCourseService.save(userCourseModelToSave);

        return status(CREATED).body(userCourseModel);

    }

    @Monitored
    @DeleteMapping("users/courses/{courseId}")
    public ResponseEntity<Object> deleteUserCourse(@PathVariable("courseId") UUID courseId) {
        if(!userCourseService.existsByCourseId(courseId)){
            return status(NOT_FOUND).body("UserCourse not found.");
        }
        userCourseService.deleteAllByCourseId(courseId);
        return status(OK).body("UserCourse deleted successfully.");
    }

}