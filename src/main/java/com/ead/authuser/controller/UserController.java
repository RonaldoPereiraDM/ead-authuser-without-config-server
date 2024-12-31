package com.ead.authuser.controller;

import com.ead.authuser.configs.annotations.Monitored;
import com.ead.authuser.dto.UserRecordDto;
import com.ead.authuser.models.UserModel;
import com.ead.authuser.service.UserService;
import com.ead.authuser.specification.SpecificationTemplate;
import com.fasterxml.jackson.annotation.JsonView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

import static com.ead.authuser.specification.SpecificationTemplate.userCourseId;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.OK;
import static org.springframework.http.ResponseEntity.status;

@RestController
@RequestMapping("/users")
public class UserController {

    private Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Monitored
    @GetMapping
    public ResponseEntity<Page<UserModel>> getAllUsers(
            SpecificationTemplate.UserSpec spec,
            Pageable pageable,
            @RequestParam(required = false) UUID courseId
    ) {
        Page<UserModel> userModelPage = (courseId != null) ?
                userService.findAll(userCourseId(courseId).and(spec), pageable) :
                userService.findAll(spec, pageable);;

        if(!userModelPage.isEmpty()){
            for (UserModel user : userModelPage.toList()){
                user.add(
                        linkTo(methodOn(UserController.class).getOneUser(user.getUserId())).withSelfRel()
                );
            }
        }

        return status(OK).body(userModelPage);
    }

    @Monitored
    @GetMapping("/{userId}")
    public ResponseEntity<UserModel> getOneUser(@PathVariable("userId") UUID userId) {
        Optional<UserModel> userModel = userService.findbyId(userId);
        return status(OK).body(userModel.get());
    }

    @Monitored
    @DeleteMapping("/{userId}")
    public ResponseEntity<Object> deleteUser(@PathVariable("userId") UUID userId) {
        logger.debug("DELETE deleteUser userId received {} ",userId);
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
        logger.debug("UPDATE updateUser userId received {} ",userId);
        UserModel userModel = userService.updateUser(userRecordDto, userService.findbyId(userId).get());
        logger.info("UPDATED updateUser userId received {} ",userId);
        return status(OK).body(userModel);
    }

    @Monitored
    @PutMapping("/{userId}/password")
    public ResponseEntity<Object> updatePassword(
            @PathVariable("userId") UUID userId,
            @RequestBody
            @Validated(UserRecordDto.UserView.PasswordPut.class)
            @JsonView(UserRecordDto.UserView.PasswordPut.class)
            UserRecordDto userRecordDto
    ) {
        logger.debug("UPDATE passwordUser userId received {} ", userId);
        Optional<UserModel> userModelOp = userService.findbyId(userId);

        if (!userModelOp.get().getPassword().equals(userRecordDto.oldPassword())) {
            logger.warn("Mismatched old password! userdId {}", userId);
            return status(CONFLICT).body("Error: Mismatched old password!");
        }
        userService.updatePassword(userRecordDto, userModelOp.get());
        logger.info("UPDATED passwordUser userId received {} ", userId);
        return ResponseEntity.status(OK).body("Password updated sucessfully.");
    }

    @Monitored
    @PutMapping("/{userId}/image")
    public ResponseEntity<Object> updateImage(
            @PathVariable("userId") UUID userId,
            @RequestBody
            @Validated(UserRecordDto.UserView.ImagePut.class)
            @JsonView(UserRecordDto.UserView.ImagePut.class)
            UserRecordDto userRecordDto
    ) {
        logger.debug("UPDATE imageUser userRecordDto received {} ", userRecordDto);
        Optional<UserModel> userModelOp = userService.findbyId(userId);
        UserModel userModel = userService.updateImage(userRecordDto, userModelOp.get());
        logger.info("UPDATED imagedUser userId received {} ", userId);
        return status(OK).body(userModel);
    }

}