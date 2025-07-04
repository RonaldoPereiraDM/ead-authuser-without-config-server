package com.ead.authuser.service.impl;

import com.ead.authuser.dto.UserEventDto;
import com.ead.authuser.dto.UserRecordDto;
import com.ead.authuser.enums.ActionType;
import com.ead.authuser.enums.RoleType;
import com.ead.authuser.enums.UserStatus;
import com.ead.authuser.enums.UserType;
import com.ead.authuser.exception.NotFoundException;
import com.ead.authuser.models.RoleModel;
import com.ead.authuser.models.UserModel;
import com.ead.authuser.publisher.UserEventPublisher;
import com.ead.authuser.repository.UserRepository;
import com.ead.authuser.service.RoleService;
import com.ead.authuser.utils.factory.UserFactory;
import com.ead.authuser.utils.factory.builder.UserRecordBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;

import static com.ead.authuser.enums.ActionType.*;
import static com.ead.authuser.enums.RoleType.*;
import static com.ead.authuser.enums.UserStatus.ACTIVE;
import static com.ead.authuser.enums.UserType.*;
import static com.ead.authuser.utils.factory.UserFactory.createUser;
import static java.util.Arrays.stream;
import static java.util.UUID.randomUUID;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Given a UserService")
class UserServiceImplTest {

    UserModel admin = createUser(randomUUID(), "admin123", "admin@sistema.com", "senha123",
            "Administrador Sistema", UserType.ADMIN, ACTIVE,
            "011 98545 7565", "www.aws.com/dfsodnfjosdnfo34j5n4i.jpg");

    UserModel student = createUser(randomUUID(), "joao_silva", "joao@email.com", "minhasenha",
            "João Silva", UserType.STUDENT, ACTIVE,
            "011 84451 7541", "www.aws.com/dfsodnfjosdnfo34j5n4i.jpg");

    UserModel defaultUser = createUser(randomUUID(), "maria_santos", "maria@email.com",
            "senha456", "Maria Santos",UserType.STUDENT, ACTIVE,
            "011 65248 3598", "www.aws.com/duhfdndue65165.jpg");

    @Mock
    private Logger logger;

    @Mock
    private UserEventPublisher userEventPublisher;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleService roleService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userServiceImpl;

    private UserRecordBuilder userRecordBuilder = new UserRecordBuilder();

    RoleModel roleUser = new RoleModel();

    @BeforeEach
    public void init(){
        roleUser.setRoleId(UUID.randomUUID());
    }


    @Nested
    @DisplayName("When is called")
    class WhenWeWriteAssertionsForElements {

        @DisplayName("Then should list all courses")
        @Test
        public void shouldListAllCourses() {
            //given
            List<UserModel> expectedAllUsers = List.of(admin, student, defaultUser);

            //when
            when(userRepository.findAll()).thenReturn(expectedAllUsers);
            List<UserModel> actualAllUsers = userServiceImpl.findAll();

            //then
            assertNotNull(actualAllUsers);
            assertEquals(expectedAllUsers, actualAllUsers);
            assertThat(actualAllUsers, hasSize(3));
            assertThat(actualAllUsers, equalTo(actualAllUsers));
            assertThat(actualAllUsers, hasItem(admin));
            assertThat(actualAllUsers, hasItem(student));
            assertThat(actualAllUsers, hasItem(defaultUser));
        }

        @DisplayName("Then should find a user by userId")
        @Test
        public void shouldFindByUserId(){
            //given
            UUID userId = student.getUserId();
            Optional<UserModel> optionalUserStudent = Optional.of(student);

            //when
            when(userRepository.findById(userId)).thenReturn(optionalUserStudent);
            Optional<UserModel> userModelOptional = userServiceImpl.findbyId(userId);
            UserModel userModel = userModelOptional.get();

            //Then
            assertNotNull(userModel);
            assertEquals(student.getUserId(), userModel.getUserId());
            assertEquals(student.getUsername(), userModel.getUsername() );
            assertEquals(student.getEmail(), userModel.getEmail());
            assertEquals(student.getPassword(), userModel.getPassword());
            assertEquals(student.getFullName(), userModel.getFullName());
            assertEquals(student.getUserStatus(), userModel.getUserStatus());
            assertEquals(student.getUserType(), userModel.getUserType());
            assertEquals(student.getPhoneNumber(), userModel.getPhoneNumber());
            assertEquals(student.getImageUrl(), userModel.getImageUrl());
            assertEquals(student.getRoles(), userModel.getRoles());

        }

        @DisplayName("Then should throw NotFoundException when User didn't exists")
        @Test
        public void shouldThrownNotFoundException(){
            //given
            UUID userId = student.getUserId();
            Optional<UserModel> optionalUserStudent = Optional.of(student);

            //when
            when(userRepository.findById(userId)).thenReturn(Optional.empty());
            NotFoundException notFoundException = assertThrows(NotFoundException.class, () -> userServiceImpl.findbyId(userId));

            //Then
            assertNotNull(notFoundException);
            assertThat("Error: User not found.", is(notFoundException.getMessage()));

        }

        @DisplayName("Then should delete a User")
        @Test
        public void shouldDeleteAUser() {
            //given
            UserModel userToDelete = student;

            //when
            doNothing().when(userRepository).delete(student);
            userServiceImpl.delete(userToDelete);

            //then
            //verify(userEventPublisher, times(1)).publishUserEvent(any()); verifica se método foi chamado

            //verifica como o objeto UserEvent foi instanciado - deve ter os mesmo dados do user excluído
            verify(userEventPublisher).publishUserEvent(argThat(user ->
                    user.getUserId().equals(userToDelete.getUserId())
                    && user.getUsername().equals(userToDelete.getUsername())
                    && user.getEmail().equals(userToDelete.getEmail())
                    && user.getFullName().equals(userToDelete.getFullName())
                    && stream(UserStatus.values())
                            .anyMatch(ut -> ut.toString().equals(user.getUserStatus()))
                    && stream(UserType.values())
                            .anyMatch(ut -> ut.toString().equals(user.getUserType()))
                    && user.getPhoneNumber().equals(userToDelete.getPhoneNumber())
                    && user.getImageUrl().equals(userToDelete.getImageUrl())
                    && user.getActionType().equals(DELETE.toString())
                    ));
        }

        @DisplayName("Then should register a user")
        @Test
        public void shouldRegisterUser() {

            ArgumentCaptor<UserModel> userArgumentCaptor = ArgumentCaptor.forClass(UserModel.class);
            //ArgumentCaptor<UserEventDto> userEventDtoArgumentCaptor = ArgumentCaptor.forClass(UserEventDto.class);

            UUID userIDFromJpa = UUID.randomUUID();

            String username = "maria_santos";
            String email = "maria@email.com";
            String password = "senha";
            String fullName = "Maria Santos";
            String phoneNumber = "011 98545 7565";
            String imageUrl = "www.aws.com/dfsodnfjosdnfo34j.jpg";

            roleUser.setRoleName(ROLE_USER);

            UserModel userModel = createUser(userIDFromJpa, username, email, password,
                    fullName, USER, ACTIVE,
                    phoneNumber, imageUrl);
            userModel.setRoles(Set.of(roleUser));

            UserRecordDto userRecordDto = UserFactory.builder()
                    .userName(username)
                    .email(email)
                    .password(password)
                    .fullName(fullName)
                    .phoneNumber(phoneNumber)
                    .imageUrl(imageUrl)
                    .buildUserRegistrationPost();

            when(roleService.findByRoleName(ROLE_USER)).thenReturn(roleUser);
            when(passwordEncoder.encode(any())).thenReturn("$2a$12$DlfnjD4YgCNbDEtgd/ITeOj.jmUZpuz1i4gt51YzetW/iKY2O3bqa");
            when(userRepository.save(userArgumentCaptor.capture())).thenAnswer(
                    invocation -> {
                        UserModel userModelAC = userArgumentCaptor.getValue();
                        assertNull(userModelAC.getUserId());
                        userModelAC.setUserId(userIDFromJpa);

                        return userModelAC;
                    });

            userServiceImpl.registerUser(userRecordDto);

            UserModel capturedUser = userArgumentCaptor.getValue();

            assertNotNull(capturedUser);
            assertEquals(userModel.getUsername(), capturedUser.getUsername());
            assertEquals(userIDFromJpa, capturedUser.getUserId());
            assertEquals(userModel.getEmail(), capturedUser.getEmail());
            assertNotNull(capturedUser.getPassword());
            assertEquals(userModel.getFullName(), capturedUser.getFullName());
            assertEquals(userModel.getPhoneNumber(), capturedUser.getPhoneNumber());
            assertEquals(userModel.getImageUrl(), capturedUser.getImageUrl());

            assertEquals(ACTIVE, capturedUser.getUserStatus());
            assertEquals(USER, capturedUser.getUserType());
            assertThat(capturedUser.getRoles(), hasItem(roleUser));

            //validar o que foi mandado pelo publisher
            verify(userEventPublisher).publishUserEvent(argThat(user ->
                    user.getUserId().equals(userModel.getUserId())
                            && user.getUsername().equals(userModel.getUsername())
                            && user.getEmail().equals(userModel.getEmail())
                            && user.getFullName().equals(userModel.getFullName())
                            && stream(UserStatus.values())
                                .anyMatch(ut -> ut.toString().equals(user.getUserStatus()))
                            && stream(UserType.values())
                                .anyMatch(ut -> ut.toString().equals(user.getUserType()))
                            && user.getPhoneNumber().equals(userModel.getPhoneNumber())
                            && user.getImageUrl().equals(userModel.getImageUrl())
                            && user.getActionType().equals(CREATE.toString())
            ));
        }

        @DisplayName("Then find a user by username")
        @Test
        public void shouldFindUserByUsername() {

            ArgumentCaptor<UserModel> userArgumentCaptor = ArgumentCaptor.forClass(UserModel.class);

            //given
            String adminUsername = admin.getUsername();

            //when
            when(userRepository.existsByUserName(adminUsername)).thenReturn(true);
            boolean existsByUserName = userServiceImpl.existsByUserName(adminUsername);

            assertTrue(existsByUserName);
        }

        @DisplayName("Then find a user by username")
        @Test
        public void shouldFindUserByEmail() {
            //given
            String adminEmail = admin.getEmail();

            //when
            when(userRepository.existsByEmail(adminEmail)).thenReturn(true);
            boolean existsByUserName = userServiceImpl.existsByEmail(adminEmail);

            //then
            assertTrue(existsByUserName);
        }

        @DisplayName("Then update User")
        @Test
        public void shouldUpdateUser() {
            ArgumentCaptor<UserModel> userModelAC = ArgumentCaptor.forClass(UserModel.class);

            //given
            UserRecordDto userRecordDto = userRecordBuilder
                        .fullName("Maria Santos Martins")
                        .phoneNumber("085 98411 4752")
                    .buildUserUserPut();

            //when
            when(userRepository.save(userModelAC.capture())).thenReturn(defaultUser);

            userServiceImpl.updateUser(userRecordDto, defaultUser);

            //then
            assertNotNull(userModelAC.getValue());
            assertThat(userModelAC.getValue().getFullName(), is(defaultUser.getFullName()));
            assertThat(userModelAC.getValue().getUserId(), is(defaultUser.getUserId()));
            assertThat(userModelAC.getValue().getPhoneNumber(), is(defaultUser.getPhoneNumber()));
            assertNotNull(userModelAC.getValue().getLastUpdateDate());

            //then - valid UserEventDto send to publisher
            verify(userEventPublisher).publishUserEvent(argThat(user ->
                    user.getUserId().equals(defaultUser.getUserId())
                            && user.getUsername().equals(defaultUser.getUsername())
                            && user.getEmail().equals(defaultUser.getEmail())
                            && user.getFullName().equals(defaultUser.getFullName())
                            && stream(UserStatus.values())
                            .anyMatch(ut -> ut.toString().equals(user.getUserStatus()))
                            && stream(UserType.values())
                            .anyMatch(ut -> ut.toString().equals(user.getUserType()))
                            && user.getPhoneNumber().equals(defaultUser.getPhoneNumber())
                            && user.getImageUrl().equals(defaultUser.getImageUrl())
                            && user.getActionType().equals(UPDATE.toString())
            ));

        }

        @DisplayName("Then should update user password")
        @Test
        public void shouldNotUpdateUser() {
            //given
            UserRecordDto userRecordDto = userRecordBuilder
                    .password("123!@#$#$#4")
                    .oldPassword("qwert!@#$#")
                    .buildUserPasswordPut();
            UserModel updateStudent = student;
            //when
            when(passwordEncoder.encode(any()))
                    .thenReturn("$2a$12$DlfnjD4YgCNbDEtgd/ITeOj.jmUZpuz1i4gt51YzetW/iKY2O3bqa");
            when(userRepository.save(student)).thenReturn(updateStudent);
            //then
            UserModel userModel = userServiceImpl.updatePassword(userRecordDto, updateStudent);
            verify(passwordEncoder).encode(
                    argThat(password -> password.equals(userRecordDto.password()))
            );
        }

        @DisplayName("Then should update user image")
        @Test
        public void shouldNotUpdateUserImage() {
            //given
            UserRecordDto userRecordDto = userRecordBuilder
                    .imageUrl("www.aws.com/bucket/adsdunaus.jpeg")
                    .buildUserImagePut();

            String newImageUrl = "www.aws.com/bucket/asdasd15487.jpeg";

            when(userRepository.save(student)).thenReturn(student);
            //then - valid UserEventDto send to publisher

            userServiceImpl.updateImage(userRecordDto, student);

            verify(userEventPublisher).publishUserEvent(argThat(user ->
                    user.getUserId().equals(student.getUserId())
                            && user.getUsername().equals(student.getUsername())
                            && user.getEmail().equals(student.getEmail())
                            && user.getFullName().equals(student.getFullName())
                            && stream(UserStatus.values())
                            .anyMatch(ut -> ut.toString().equals(user.getUserStatus()))
                            && stream(UserType.values())
                            .anyMatch(ut -> ut.toString().equals(user.getUserType()))
                            && user.getPhoneNumber().equals(student.getPhoneNumber())
                            && user.getImageUrl().equals(student.getImageUrl())
                            && user.getActionType().equals(UPDATE.toString())
            ));
        }

        @DisplayName("Then should update User to Instructor")
        @Test
        public void shouldUpdateUserImage() {
            //given
            UserModel updateUserToInstructor = student;
            roleUser.setRoleName(ROLE_INSTRUCTOR);

            //when
            when(roleService.findByRoleName(ROLE_INSTRUCTOR)).thenReturn(roleUser);
            when(userRepository.save(student)).thenReturn(student);

            //then
            userServiceImpl.registerInstructor(updateUserToInstructor);
            verify(userEventPublisher).publishUserEvent(argThat(user ->
                    user.getUserId().equals(student.getUserId())
                            && user.getUsername().equals(student.getUsername())
                            && user.getEmail().equals(student.getEmail())
                            && user.getFullName().equals(student.getFullName())
                            && stream(UserStatus.values()).toList().contains(ACTIVE)
                            && stream(UserType.values()).toList().contains(INSTRUCTOR)
                            && user.getPhoneNumber().equals(student.getPhoneNumber())
                            && user.getImageUrl().equals(student.getImageUrl())
                            && user.getActionType().equals(UPDATE.toString())
            ));
        }

        @DisplayName("Then should register admin user")
        @Test
        public void shouldRegisterAdminUser() {
            //given
            roleUser.setRoleName(ROLE_ADMIN);

            String username = "maria_santos";
            String email = "maria@email.com";
            String fullName = "Maria Santos";
            String phoneNumber = "011 98545 7565";
            String imageUrl = "www.aws.com/dfsodnfjosdnfo34j.jpg";

            UserRecordDto adminUserRecordDto = UserFactory.builder()
                    .userName(username)
                    .email(email)
                    .fullName(fullName)
                    .phoneNumber(phoneNumber)
                    .imageUrl(imageUrl)
                    .buildUserRegistrationPost();

            //when
            when(roleService.findByRoleName(ROLE_ADMIN)).thenReturn(roleUser);
            when(userRepository.save(student)).thenReturn(student);

            //then
            userServiceImpl.registerUserAdmin(adminUserRecordDto);
            verify(userEventPublisher).publishUserEvent(argThat(user ->
                            user.getUsername().equals(username)
                            && user.getEmail().equals(email)
                            && user.getFullName().equals(fullName)
                            && user.getUserStatus().equals(ACTIVE.toString())
                            && user.getUserType().equals(ADMIN.toString())
                            && user.getPhoneNumber().equals(phoneNumber)
                            && user.getImageUrl().equals(imageUrl)
                            && user.getActionType().equals(CREATE.toString())
            ));
        }

        @DisplayName("Then should update user by payment events")
        @Test
        public void shouldUpdateUserByPaymentEvents() {
            when(userRepository.save(student)).thenReturn(student);
            userServiceImpl.updateUserByPaymentEvents(student);

            verify(userEventPublisher).publishUserEvent(argThat(user ->
                    user.getUsername().equals(student.getUsername())
                            && user.getEmail().equals(student.getEmail())
                            && user.getFullName().equals(student.getFullName())
                            && user.getUserStatus().equals(ACTIVE.toString())
                            && user.getUserType().equals(STUDENT.toString())
                            && user.getPhoneNumber().equals(student.getPhoneNumber())
                            && user.getImageUrl().equals(student.getImageUrl())
                            && user.getActionType().equals(UPDATE.toString())
            ));
        }

    }
}


