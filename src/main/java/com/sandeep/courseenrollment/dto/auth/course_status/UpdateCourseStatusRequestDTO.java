package com.sandeep.courseenrollment.dto.auth.course_status;

import com.sandeep.courseenrollment.enums.CourseStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

/**
 * Request DTO for updating the status of a course.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCourseStatusRequestDTO
{

    /**
     * Unique identifier for the course.
     */
    @Schema(description = "Unique course identifier", example = "1234567890")
    @NotBlank(message = "Course ID is required")
    @Length(max = 10, message = "courseId must be of 10 chars")
    private String courseId;

    /**
     * New status to be applied to the course.
     */
    @Schema(description = "Updated course status", example = "ACTIVE")
    @NotNull(message = "Status is required")
    private CourseStatus status;

}