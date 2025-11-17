package com.sandeep.courseenrollment.dto.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for accepting Enrollment creation or update requests.
 * Contains student and course references by ID.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request payload for creating or updating an enrollment")
public class EnrollmentRequestDTO {

    /**
     * 10-digit unique student identifier.
     */
    @Schema(description = "10-digit student ID", example = "1234567890")
    @NotBlank(message = "Student ID is required")
    private String studentId;

    /**
     * Unique course identifier.
     */
    @Schema(description = "Unique course ID", example = "1234567890")
    @NotBlank(message = "Course ID is required")
    private String courseId;

}
