package com.sandeep.courseenrollment.enums;

import io.swagger.v3.oas.annotations.Hidden;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

/**
 * An enumeration representing the possible status states of a course.
 * This enum is used to track the progress of a student's enrollment
 * in a course, from initial creation to completion or deletion.
 * <p>
 * This class is annotated with {@link Hidden} to exclude it from
 * the OpenAPI documentation, as it primarily serves as an internal
 * representation.
 * </p>
 */
@Getter
@Slf4j
@Hidden
public enum CourseStatus
{

    /**
     * The course has been created but has not yet started.
     */
    CREATED,

    /**
     * The course is currently in progress. The student has
     * started attending or working on the course.
     */
    IN_PROGRESS,

    /**
     * The course has been successfully completed by the student.
     */
    COMPLETED,

    /**
     * The course has been deleted.
     */
    DELETED;

}
