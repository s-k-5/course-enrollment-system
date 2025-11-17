package com.sandeep.courseenrollment.dto.student;

import com.sandeep.courseenrollment.enums.StudentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for sending student details in API responses.
 * Includes audit fields to reflect when the record was created or modified.
 */
@Schema(description = "Response payload for student details")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentResponseDTO {

    /**
     * Unique Autogenerate Student Id.
     */
    @Schema(example = "1234567890", description = "10-digit unique student identifier")
    private String studentId;

    /**
     * Full name of the student.
     */
    @Schema(description = "Student's full name", example = "Sandeep Kumar")
    private String name;

    /**
     * Mobile number.
     */
    @Schema(description = "Student's mobile number", example = "9876543210")
    private String mobile;

    /**
     * Email address.
     */
    @Schema(description = "Student's email address", example = "sandeep@example.com")
    private String email;

    /**
     * Date of birth.
     */
    @Schema(description = "Date of birth", example = "2000-05-15")
    private LocalDate dob;

    /**
     * Timestamp when the student record was created.
     */
    @Schema(description = "Date when student was created", example = "2025-08-01T10:30:00")
    private LocalDateTime createdAt;

    /**
     * Timestamp when the student record was last updated.
     */
    @Schema(description = "Date when student was last updated", example = "2025-08-02T14:45:00")
    private LocalDateTime updatedAt;

    /**
     * Username mapped from User entity.
     */
    @Schema(description = "Unique username mapped from User entity", example = "9811223344")
    private String username;

    /**
     * Role assigned to the student (e.g., ROLE_STUDENT).
     */
    @Schema(description = "Role assigned to the student", example = "ROLE_STUDENT")
    private String role;

    /**
     * Current status of the student.
     */
    @Schema(description = "Current status of the student", example = "ACTIVE")
    private StudentStatus studentStatus;

}
