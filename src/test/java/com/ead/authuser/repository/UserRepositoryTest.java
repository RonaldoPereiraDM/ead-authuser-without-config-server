package com.ead.authuser.repository;

import DataBuilder.RoleTestDataBuilder;
import DataBuilder.UserTestDataBuilder;
import com.ead.authuser.enums.RoleType;
import com.ead.authuser.models.RoleModel;
import com.ead.authuser.models.UserModel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;


@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:ead-authuser-db",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false"
})
@DisplayName("UserRepository Slice Tests")
class UserRepositoryTest {

    public static final String userUserName = "masterMaster";
    public static final String userEmail = "masterMaster@gmail.com";
    @Autowired
    private UserRepository userRepository;

    private UserModel testUserModel;

    @Autowired
    private RoleRepository roleRepository;

    @BeforeEach
    public void setUp() {
        RoleModel studentRole = roleRepository.save(RoleTestDataBuilder.aDefaultStudentRole());
        testUserModel = userRepository.save(
                UserTestDataBuilder.aDefaultUser()
                        .withRoles(Set.of(studentRole))
                        .build()
        );
    }

    @AfterEach
    public void tearDown() {
        roleRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Should verify user exists by username")
    void shouldExistsUserByUserNameWhenSaved() {
        boolean existsByUserName = userRepository.existsByUserName(userUserName);
        assertThat(existsByUserName, is(true));
    }

    @Test
    @DisplayName("Should verify user exists by email")
    void shouldExistsUserByEmailWhenSaved() {
        boolean existsByEmail = userRepository.existsByEmail(userEmail);
        assertThat(existsByEmail, is(true));
    }

    @Test
    @DisplayName("Should retrieve user by ID with associated student role")
    void shouldFoundByIdWhenSaved() {
        assertThat(testUserModel.getUserId(), is(notNullValue()));
        Optional<UserModel> userModelOptional = userRepository.findById(testUserModel.getUserId());

        assertThat(userModelOptional.isPresent(), is(true));
        assertUserRoles(userModelOptional.get().getRoles());
    }

    @Test
    @DisplayName("Should retrieve user by username with associated student role")
    void shouldFoundByUserNameWhenSaved() {
        Optional<UserModel> userModelOptional = userRepository.findByUserName(userUserName);
        assertThat(userModelOptional.isPresent(), is(true));
        assertUserRoles(userModelOptional.get().getRoles());
    }

    private void assertUserRoles(Set<RoleModel> userRoles) {
        assertThat(userRoles, contains(RoleTestDataBuilder.aDefaultStudentRole()));
    }

}