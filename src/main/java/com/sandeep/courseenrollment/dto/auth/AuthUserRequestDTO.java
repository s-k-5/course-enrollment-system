package com.sandeep.courseenrollment.dto.auth;

import com.sandeep.courseenrollment.enums.AuthUserStatus;
import com.sandeep.courseenrollment.enums.RoleName;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object used for creating or updating a User.
 * Represents the request payload when registering or managing users.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthUserRequestDTO
{

    /**
     * Unique username used for login.
     * Typically, a studentId or instructorId.
     */
    @Schema(description = "Unique username (studentId or instructorId)", example = "student123")
    @NotBlank(message = "Username is mandatory")
    @Size(min = 5, max = 10, message = "userName must be 5–10 characters")
    private String userName;

    /**
     * User's password in plain text.
     * Must meet application security policies.
     */
    @Schema(description = "Password for the account", example = "StrongP@ssw0rd")
    @NotBlank(message = "Password is mandatory")
    @Size(min = 8, max = 16, message = "password must be 8–16 characters")
    private String password;

    /**
     * Current status of the user account.
     */
    @Schema(description = "Current status of the user account", example = "ACTIVE")
    private AuthUserStatus authUserStatus;

    /**
     * Role assigned to the user.
     */
    @Schema(description = "Role of the user", example = "STUDENT")
    private RoleName roleName;

}
