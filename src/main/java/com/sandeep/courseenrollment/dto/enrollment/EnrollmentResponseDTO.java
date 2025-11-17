package com.sandeep.courseenrollment.dto.enrollment;

import com.sandeep.courseenrollment.dto.course.CourseResponseDTO;
import com.sandeep.courseenrollment.dto.student.StudentResponseDTO;
import com.sandeep.courseenrollment.enums.EnrollmentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for sending enrollment details in API responses.
 * Includes audit fields and status information.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response payload for enrollment details")
public class EnrollmentResponseDTO {

    /**
     * Unique enrollment identifier.
     */
    @Schema(description = "Unique 10-digit enrollment ID", example = "9225852365")
    private String enrollmentId;

    /**
     * Current enrollment status.
     */
    @Schema(description = "Enrollment status", example = "ENROLLED")
    private EnrollmentStatus status;

    /**
     * Date when the student was enrolled.
     */
    @Schema(description = "Enrollment date", example = "2025-08-03")
    private LocalDate enrollmentDate;

    /**
     * Date when the student completed the course (nullable).
     */
    @Schema(description = "Dropped date", example = "2025-12-01")
    private LocalDate droppedDate;

    /**
     * Associated student with enrollment.
     */
    @Schema(description = "Details of the enrolled student")
    private StudentResponseDTO student;

    /**
     * Associated course with enrollment.
     */
    @Schema(description = "Details of the enrolled course")
    private CourseResponseDTO course;

    /**
     * Record creation time.
     */
    @Schema(description = "Created at timestamp", example = "2025-08-03T10:30:00")
    private LocalDateTime createdAt;

    /**
     * Record last update time.
     */
    @Schema(description = "Updated at timestamp", example = "2025-08-03T14:00:00")
    private LocalDateTime updatedAt;

}
