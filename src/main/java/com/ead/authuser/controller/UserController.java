package com.ead.authuser.controller;

import com.ead.authuser.models.UserModel;
import com.ead.authuser.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<UserModel>> getAllUsers(){
        List<UserModel> userModels = userService.findAll();
        return ResponseEntity.status(HttpStatus.OK).body(userModels);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserModel> getOneUser(@PathVariable("userId") UUID userId){
        Optional<UserModel> userModel = userService.findbyId(userId);
        return ResponseEntity.status(HttpStatus.OK).body(userModel.get());
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Object> deleteUser(@PathVariable("userId") UUID userId){
        userService.delete(userService.findbyId(userId).get());
        return ResponseEntity.status(HttpStatus.OK).body("User deleted successfully.");
    }

}