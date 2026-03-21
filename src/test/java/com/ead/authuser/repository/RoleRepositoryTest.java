package com.ead.authuser.repository;

import com.ead.authuser.enums.RoleType;
import com.ead.authuser.models.RoleModel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static DataBuilder.RoleTestDataBuilder.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:ead-authuser-db",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false"
})
@DisplayName("RoleRepository Slice Tests")
public class RoleRepositoryTest {

    @Autowired
    private RoleRepository roleRepository;

    @BeforeEach
    void setUp() {
        roleRepository.save(aDefaultUserRole());
        roleRepository.save(aDefaultStudentRole());
        roleRepository.save(anAdminRole());
        roleRepository.save(anInstructorRole());
    }

    @AfterEach
    void tearDown() {
        roleRepository.deleteAll();
    }

    @ParameterizedTest
    @DisplayName("Should find instructor role by RoleType")
    @EnumSource(RoleType.class)
    void shouldFindRoleByRoleType(RoleType roleType) {
        Optional<RoleModel> found = roleRepository.findByRoleName(roleType);

        assertThat(found.isPresent(), is(true));
        assertThat(found.get().getRoleName().name(), is(roleType.name()));
    }

}