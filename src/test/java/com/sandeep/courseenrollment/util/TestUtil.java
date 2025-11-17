package com.sandeep.courseenrollment.util;

import com.sandeep.courseenrollment.entity.AuthUser;
import com.sandeep.courseenrollment.entity.Course;
import com.sandeep.courseenrollment.entity.Instructor;
import com.sandeep.courseenrollment.entity.Role;
import com.sandeep.courseenrollment.enums.AuthUserStatus;
import com.sandeep.courseenrollment.enums.RoleName;

import java.math.BigDecimal;

public class TestUtil {

    public static Role createStudentRole() {
        Role role = new Role();
        role.setId(1L);
        role.setRoleName(RoleName.ROLE_STUDENT);
        return role;
    }

    public static Role createInstructorRole() {
        Role role = new Role();
        role.setId(2L);
        role.setRoleName(RoleName.ROLE_INSTRUCTOR);
        return role;
    }

    public static AuthUser createUser(String username, Role role) {
        AuthUser authUser = new AuthUser();
        authUser.setId(1L);
        authUser.setUserName(username);
        authUser.setRole(role);
        authUser.setAuthUserStatus(AuthUserStatus.ACTIVE);
        authUser.setPassword("encodedPassword");
        return authUser;
    }

    public static Course buildCourse(Instructor instructor) {
        return Course.builder()
                .id(1L)
                .courseId("COUR1234")
                .title("Java Backend Development")
                .description("Covers Java, Spring Boot, Hibernate, REST APIs")
                .duration(BigDecimal.valueOf(120))
                .fee(BigDecimal.valueOf(14999.50))
                .instructor(instructor)
                .build();
    }
}
