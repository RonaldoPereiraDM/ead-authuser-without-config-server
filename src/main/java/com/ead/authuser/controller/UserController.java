package com.ead.authuser.controller;

import com.ead.authuser.dto.UserRecordDto;
import com.ead.authuser.models.UserModel;
import com.ead.authuser.service.UserService;
import com.fasterxml.jackson.annotation.JsonView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.OK;
import static org.springframework.http.ResponseEntity.status;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<Page<UserModel>> getAllUsers(
            Pageable pageable
    ){
        Page<UserModel> userModelPage = userService.findAll(pageable);
        return status(OK).body(userModelPage);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserModel> getOneUser(@PathVariable("userId") UUID userId){
        Optional<UserModel> userModel = userService.findbyId(userId);
        return status(OK).body(userModel.get());
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Object> deleteUser(@PathVariable("userId") UUID userId){
        userService.delete(userService.findbyId(userId).get());
        return status(OK).body("User deleted successfully.");
    }

    @PutMapping("/{userId}")
    public ResponseEntity<Object> updateUser(
            @PathVariable("userId") UUID userId,
            @RequestBody
            @Validated(UserRecordDto.UserView.UserPut.class)
            @JsonView(UserRecordDto.UserView.UserPut.class)
            UserRecordDto userRecordDto
    ) {
        UserModel userModel = userService.updateUser(userRecordDto, userService.findbyId(userId).get());
        return status(OK).body(userModel);
    }

    @PutMapping("/{userId}/password")
    public ResponseEntity<Object> updatePassword(
            @PathVariable("userId") UUID userId,
            @RequestBody
            @Validated(UserRecordDto.UserView.PasswordPut.class)
            @JsonView(UserRecordDto.UserView.PasswordPut.class)
            UserRecordDto userRecordDto
    ) {
        Optional<UserModel> userModelOp = userService.findbyId(userId);

        if(!userModelOp.get().getPassword().equals(userRecordDto.oldPassword())){
            return status(CONFLICT).body("Error: Mismatched old password!");
        }
        userService.updatePassword(userRecordDto, userModelOp.get());
        return ResponseEntity.status(OK).body("Password updated sucessfully.");
    }

    @PutMapping("/{userId}/image")
    public ResponseEntity<Object> updateImage(
            @PathVariable("userId") UUID userId,
            @RequestBody
            @Validated(UserRecordDto.UserView.ImagePut.class)
            @JsonView(UserRecordDto.UserView.ImagePut.class)
            UserRecordDto userRecordDto
    ) {
        Optional<UserModel> userModelOp = userService.findbyId(userId);
        UserModel userModel = userService.updateImage(userRecordDto, userModelOp.get());
        return status(OK).body(userModel);
    }

}