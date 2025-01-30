package com.ead.authuser.service.impl;

import com.ead.authuser.configs.annotations.Monitored;
import com.ead.authuser.dto.UserEventDto;
import com.ead.authuser.dto.UserRecordDto;
import com.ead.authuser.enums.UserType;
import com.ead.authuser.exception.NotFoundException;
import com.ead.authuser.models.RoleModel;
import com.ead.authuser.models.UserModel;
import com.ead.authuser.publisher.UserEventPublisher;
import com.ead.authuser.repository.UserRepository;
import com.ead.authuser.service.RoleService;
import com.ead.authuser.service.UserService;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.ead.authuser.enums.ActionType.*;
import static com.ead.authuser.enums.RoleType.ROLE_USER;
import static com.ead.authuser.enums.UserStatus.ACTIVE;
import static com.ead.authuser.enums.UserType.USER;

@Service
public class UserServiceImpl implements UserService {

    private Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserEventPublisher userEventPublisher;
    private final UserRepository userRepository;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(
            UserRepository userRepository,
            UserEventPublisher userEventPublisher,
            RoleService roleService,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.userEventPublisher = userEventPublisher;
        this.roleService = roleService;
        this.passwordEncoder = passwordEncoder;
    }

    @Monitored
    @Override
    public List<UserModel> findAll() {
        return userRepository.findAll();
    }

    @Monitored
    @Override
    public Optional<UserModel> findbyId(UUID userId) {
        Optional<UserModel> byId = userRepository.findById(userId);

        if (byId.isEmpty()) {
            logger.warn("Error: User not found for this UUID - {}.", userId);
            throw new NotFoundException("Error: User not found.");
        }

        logger.info("[SERVICE] User finded with id - {}.", byId.get().getUserId());
        return userRepository.findById(userId);
    }

    @Monitored
    @Override
    public void delete(UserModel userModel) {
        userRepository.delete(userModel);
        UserEventDto userEventDto = userModel.convertToUserEventDto(DELETE);
        userEventPublisher.publishUserEvent(userEventDto);
        logger.info("[SERVICE] User deleted");
    }

    @Transactional
    @Monitored
    @Override
    public UserModel registerUser(UserRecordDto userRecordDto) {
        var userModel = new UserModel();
        BeanUtils.copyProperties(userRecordDto, userModel);
        userModel.setUserStatus(ACTIVE);
        userModel.setUserType(USER);
        userModel.setCreationDate(LocalDateTime.now(ZoneId.of("UTC")));
        userModel.setLastUpdateDate(LocalDateTime.now(ZoneId.of("UTC")));
        RoleModel roleName = roleService.findByRoleName(ROLE_USER);
        String encodedPassword = passwordEncoder.encode(userModel.getPassword());
        userModel.setPassword(encodedPassword);
        userModel.getRoles().add(roleName);
        userModel = userRepository.save(userModel);
        UserEventDto userEventDto = userModel.convertToUserEventDto(CREATE);
        userEventPublisher.publishUserEvent(userEventDto);
        logger.info("[SERVICE] User saved with id {}", userModel.getUserId());
        return userModel;
    }

    @Monitored
    @Override
    public boolean existsByUserName(String username) {
        return userRepository.existsByUserName(username);
    }

    @Monitored
    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Transactional
    @Monitored
    @Override
    public UserModel updateUser(UserRecordDto userRecordDto, UserModel userModel) {
        userModel.setFullName(userRecordDto.fullName());
        userModel.setPhoneNumber(userRecordDto.phoneNumber());
        userModel.setLastUpdateDate(LocalDateTime.now(ZoneId.of("UTC")));
        UserModel userModelSaved = userRepository.save(userModel);
        UserEventDto userEventDto = userModelSaved.convertToUserEventDto(UPDATE);
        userEventPublisher.publishUserEvent(userEventDto);
        logger.info("[SERVICE] User updated with id {}", userModel.getUserId());
        return userModelSaved;
    }

    @Monitored
    @Override
    public UserModel updatePassword(UserRecordDto userRecordDto, UserModel userModel) {
        userModel.setPassword(userRecordDto.password());
        userModel.setLastUpdateDate(LocalDateTime.now(ZoneId.of("UTC")));
        userModel = userRepository.save(userModel);
        logger.info("[SERVICE] User password updated with id {}", userModel.getUserId());
        return userRepository.save(userModel);
    }

    @Transactional
    @Monitored
    @Override
    public UserModel updateImage(UserRecordDto userRecordDto, UserModel userModel) {
        userModel.setImageUrl(userRecordDto.imageUrl());
        userModel.setLastUpdateDate(LocalDateTime.now(ZoneId.of("UTC")));
        UserModel userModelSaved = userRepository.save(userModel);
        UserEventDto userEventDto = userModel.convertToUserEventDto(UPDATE);
        userEventPublisher.publishUserEvent(userEventDto);
        logger.info("[SERVICE] User image updated with id {}", userModel.getUserId());
        return userModelSaved;
    }

    @Monitored
    @Override
    public Page<UserModel> findAll(Specification<UserModel> spec, Pageable pageable) {
        Page<UserModel> all = userRepository.findAll(spec, pageable);
        logger.info("[SERVICE] Users finded {}", all.get());
        return all;
    }

    @Transactional
    @Monitored
    @Override
    public UserModel registerInstructor(UserModel userModel) {
        userModel.setUserType(UserType.INSTRUCTOR);
        userModel.setLastUpdateDate(LocalDateTime.now(ZoneId.of("UTC")));
        UserModel userModelSaved = userRepository.save(userModel);
        UserEventDto userEventDto = userModel.convertToUserEventDto(UPDATE);
        userEventPublisher.publishUserEvent(userEventDto);
        logger.info("[SERVICE] Instructor user saved with id {}", userModelSaved.getUserId());
        return userModelSaved;
    }

}