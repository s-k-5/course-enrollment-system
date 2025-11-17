package com.sandeep.courseenrollment.dto.instructor;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO for accepting Instructor creation or update requests.
 * Contains basic personal details without exposing system-generated fields.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request payload for creating or updating an instructor")
public class InstructorRequestDTO {

    /**
     * Full name of the instructor.
     */
    @Schema(description = "Full name of the instructor", example = "Dr. Sandeep Kumar")
    @NotBlank(message = "Name must not be blank")
    @Size(min = 2, max = 30, message = "Name must be 2–30 characters")
    private String name;

    /**
     * Mobile number (should be 10-digit).
     */
    @Schema(description = "Mobile number of the instructor", example = "9876543210")
    @NotBlank(message = "Mobile number must not be blank")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Mobile number must be 10 digits starting with 6-9")
    private String mobile;

    /**
     * Email address.
     */
    @Schema(description = "Email address of the instructor", example = "sandeep.instructor@example.com")
    @Email(message = "Email should be valid")
    private String email;

    /**
     * Specialization area of the instructor.
     */
    @Schema(description = "Area of specialization", example = "Data Structures & Algorithms")
    @NotBlank(message = "Specialization must not be blank")
    @Size(min = 3, max = 50, message = "Specialization must be 3–50 characters")
    private String specialization;

    /**
     * Password used for creating a system user account for the instructor.
     */
    @Schema(description = "Password for instructor", example = "StrongPass@123")
    @NotBlank(message = "Password must not be blank")
    @Size(min = 8, max = 20, message = "Password must be 8–20 characters")
    private String password;

}
