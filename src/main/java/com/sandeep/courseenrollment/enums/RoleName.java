package com.sandeep.courseenrollment.enums;

import io.swagger.v3.oas.annotations.Hidden;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

/**
 * Represents the different roles a user can have in the system.
 * Used in the User and Role entities to manage access and authorization.
 */
@Getter
@Slf4j
@Hidden
public enum RoleName
{

    /**
     * Standard role assigned to students.
     * Students can enroll in courses, view their enrollments, and access student-specific APIs.
     */
    ROLE_STUDENT,

    /**
     * Role assigned to instructors.
     * Instructors can manage their own courses, view enrolled students for their courses,
     * and access instructor-specific APIs.
     */
    ROLE_INSTRUCTOR,

    /**
     * Administrative role with full access.
     * Admins can manage courses, students, instructors, enrollments, and system settings.
     */
    ROLE_ADMIN;

}
