package com.sandeep.courseenrollment.enums;

import io.swagger.v3.oas.annotations.Hidden;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

/**
 * Represents the status of a student's enrollment in a course.
 * Used in the Enrollment entity to track the progress of a student.
 */
@Getter
@Slf4j
@Hidden
public enum EnrollmentStatus
{

    /**
     * Initial status when a student is successfully enrolled in a course.
     */
    ENROLLED,

    /**
     * Indicates that the student has withdrawn from the course before completion.
     */
    DROPPED

}
