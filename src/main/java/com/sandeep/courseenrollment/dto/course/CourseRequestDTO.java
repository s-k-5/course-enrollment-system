package com.sandeep.courseenrollment.dto.course;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * DTO for accepting course creation or update requests.
 * Contains core course details excluding system-generated fields.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request payload for creating or updating a course")
public class CourseRequestDTO {

    /**
     * Title of the course.
     */
    @Schema(description = "Title of the course", example = "Java Backend Development")
    @NotBlank(message = "Course title must not be blank")
    @Size(min = 3, max = 100, message = "Course title must be between 3 and 100 characters")
    private String title;

    /**
     * Description of the course content.
     */
    @Schema(description = "Description of the course", example = "Covers Java, Spring Boot, Hibernate, REST APIs")
    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    /**
     * Duration of the course in hours.
     */
    @Schema(description = "Duration of the course in hours (e.g., 100.0)", example = "100.0")
    @NotNull(message = "Duration is required")
    @Digits(integer = 3, fraction = 1, message = "Duration can have up to 1 decimal place")
    private BigDecimal duration;

    /**
     * Course fee.
     */
    @Schema(description = "Course fee in INR", example = "14999.50")
    @NotNull(message = "Fee must not be null")
    @DecimalMin(value = "0.0", inclusive = false, message = "Fee must be greater than 0")
    private BigDecimal fee;

    /**
     * Unique identifier of the instructor assigned to the course.
     * This links the course to its instructor.
     */
    @Schema(description = "ID of the instructor assigned to the course", example = "1234567890")
    @NotBlank(message = "Instructor ID is required")
    private String instructorId;

}
