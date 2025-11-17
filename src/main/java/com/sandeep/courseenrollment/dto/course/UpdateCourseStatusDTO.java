package com.sandeep.courseenrollment.dto.course;

import com.sandeep.courseenrollment.enums.CourseStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO used to update the status of a course.
 * <p>
 * Contains course identifier and the target status to update.
 * Used in API endpoints where admin or authorized users change course status.
 * </p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "UpdateCourseStatusDTO", description = "DTO for updating the status of a course")
public class UpdateCourseStatusDTO
{

    /**
     * Unique identifier of the course to be updated.
     */
    @NotBlank(message = "Course ID must not be blank")
    @Schema(description = "Unique identifier of the course", example = "COURSE123", required = true)
    private String courseId;

    /**
     * New status for the course.
     */
    @NotNull(message = "Course status must not be null")
    @Schema(description = "Target status for the course", example = "ACTIVE", required = true)
    private CourseStatus courseStatus;

}
