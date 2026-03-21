package DataBuilder;

import com.ead.authuser.enums.RoleType;
import com.ead.authuser.models.RoleModel;

import static com.ead.authuser.enums.RoleType.*;

public class RoleTestDataBuilder {


    public static RoleModel aDefaultUserRole() {
        RoleModel role = new RoleModel();
        role.setRoleName(ROLE_USER);
        return role;
    }

    public static RoleModel aDefaultStudentRole() {
        RoleModel role = new RoleModel();
        role.setRoleName(ROLE_STUDENT);
        return role;
    }

    public static RoleModel anAdminRole() {
        RoleModel role = new RoleModel();
        role.setRoleName(ROLE_ADMIN);
        return role;
    }

    public static RoleModel anInstructorRole() {
        RoleModel role = new RoleModel();
        role.setRoleName(ROLE_INSTRUCTOR);
        return role;
    }

    public static RoleModel aRoleWith(RoleType roleType) {
        RoleModel role = new RoleModel();
        role.setRoleName(roleType);
        return role;
    }

}
