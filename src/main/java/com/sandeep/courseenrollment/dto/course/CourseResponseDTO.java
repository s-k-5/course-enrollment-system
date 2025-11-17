package com.sandeep.courseenrollment.dto.course;

import com.sandeep.courseenrollment.enums.CourseStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for sending course details in API responses.
 * Includes audit fields to reflect when the record was created or updated.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response payload containing course details")
public class CourseResponseDTO {

    /**
     * Unique 8-character course identifier.
     */
    @Schema(description = "Unique course ID", example = "COUR1234")
    private String courseId;

    /**
     * Title of the course.
     */
    @Schema(description = "Course title", example = "Java Backend Development")
    private String title;

    /**
     * Description of the course.
     */
    @Schema(description = "Course description", example = "Covers Java, Spring Boot, Hibernate, REST APIs")
    private String description;

    /**
     * Course duration.
     */
    @Schema(description = "Duration of the course in months", example = "3.5")
    private BigDecimal duration;

    /**
     * Course fee.
     */
    @Schema(description = "Course fee in INR", example = "14999.50")
    private BigDecimal fee;

    /**
     * Unique identifier of the instructor who teaches the course.
     */
    @Schema(description = "ID of the instructor")
    private String instructorId;

    /**
     * Name of the instructor associated with the course.
     */
    @Schema(description = "Name of the instructor")
    private String instructorName;

    private CourseStatus courseStatus;

    /**
     * Timestamp when the course record was created.
     */
    @Schema(description = "Date when course was created", example = "2025-08-01T10:30:00")
    private LocalDateTime createdAt;

    /**
     * Timestamp when the course record was last updated.
     */
    @Schema(description = "Date when course was last updated", example = "2025-08-02T14:45:00")
    private LocalDateTime updatedAt;

}
