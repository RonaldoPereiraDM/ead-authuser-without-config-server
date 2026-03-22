package com.ead.authuser.service.impl;

import com.ead.authuser.enums.RoleType;
import com.ead.authuser.exception.RoleNotFoundException;
import com.ead.authuser.models.RoleModel;
import com.ead.authuser.repository.RoleRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.Optional;
import java.util.stream.Stream;

import static DataBuilder.RoleTestDataBuilder.*;
import static com.ead.authuser.enums.RoleType.*;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoleServiceImplTest {

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private RoleServiceImpl roleService;

    @DisplayName("Should find userRole by RoleType")
    @ParameterizedTest
    @MethodSource("provideUserRoles")
    void shouldFindRoleByType(RoleType roleType, RoleModel expectedRole) {
        when(roleRepository.findByRoleName(roleType)).thenReturn(Optional.of(expectedRole));
        RoleModel found = roleService.findByRoleName(roleType);

        assertThat(found).isEqualTo(expectedRole);
    }

    public static Stream<Arguments> provideUserRoles(){
        return Stream.of(
                Arguments.of(ROLE_USER, aUserRole()),
                Arguments.of(ROLE_ADMIN, anInstructorRole()),
                Arguments.of(ROLE_STUDENT, anAdminRole()),
                Arguments.of(ROLE_INSTRUCTOR, aStudentRole())
        );
    }

    @Test
    @DisplayName("Should throw RoleNotFoundException when role not found")
    void shouldThrowRoleNotFoundExceptionWhenRoleNotFound(){

        when(roleRepository.findByRoleName(any(RoleType.class)))
                .thenReturn(Optional.empty());

        RoleNotFoundException roleNotFoundException = assertThrows(RoleNotFoundException.class, () -> {
            roleService.findByRoleName(ROLE_ADMIN);
        });
        assertThat(roleNotFoundException.getMessage()).isEqualTo("Role: Role is not Found.");
    }

}