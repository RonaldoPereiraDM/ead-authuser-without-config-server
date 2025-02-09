package com.ead.authuser.controller;

import com.ead.authuser.dto.InstructorRecordDto;
import com.ead.authuser.models.UserModel;
import com.ead.authuser.service.UserService;
import jakarta.validation.Valid;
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
public class InstructorController {

    private final UserService userService;

    public InstructorController(UserService userService) {
        this.userService = userService;
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @PostMapping("/subscription")
    public ResponseEntity<Object> saveSubscriptionInstructor(
            @RequestBody @Valid InstructorRecordDto instructorRecordDto
    ) {
        UserModel userModel = userService.findbyId(instructorRecordDto.userId()).get();
        userModel = userService.registerInstructor(userModel);
        return status(OK).body(userModel);
    }
}