package com.sandeep.courseenrollment.dto.student;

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
 * DTO for accepting Student creation or update requests.
 * Contains basic personal details without exposing system-generated fields.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request payload for creating or updating a student")
public class StudentRequestDTO {

    /**
     * Full name of the student.
     */
    @Schema(description = "Full name of the student", example = "Sandeep Kumar")
    @NotBlank(message = "Name must not be blank")
    @Size(min = 2, max = 30, message = "Name must be 2–30 characters")
    private String name;

    /**
     * Mobile number (should be 10-digit).
     */
    @Schema(description = "Mobile number of the student", example = "9876543210")
    @NotBlank(message = "Mobile number must not be blank")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Mobile number must be 10 digits starting with 6-9")
    private String mobile;

    /**
     * Email address.
     */
    @Schema(description = "Email address of the student", example = "sandeep@example.com")
    @Email(message = "Email should be valid")
    private String email;

    /**
     * Date of birth.
     */
    @Schema(description = "Date of birth of the student", example = "2000-05-15")
    private LocalDate dob;

    /**
     * Password used for creating a system user account for the student.
     */
    @Schema(description = "Password for student", example = "StrongPass@123")
    @NotBlank(message = "Password must not be blank")
    @Size(min = 8, max = 20, message = "Password must be 8–20 characters")
    private String password;
}
