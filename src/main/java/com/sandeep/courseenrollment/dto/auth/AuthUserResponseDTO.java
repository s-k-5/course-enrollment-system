package com.sandeep.courseenrollment.dto.auth;

import com.sandeep.courseenrollment.enums.AuthUserStatus;
import com.sandeep.courseenrollment.enums.RoleName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Data Transfer Object returned as a response for User entity.
 * Contains essential user information but excludes sensitive data.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthUserResponseDTO
{

    /**
     * Unique username used for login.
     */
    @Schema(description = "Unique username (studentId or instructorId)", example = "1234567890")
    private String userName;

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

    /**
     * Timestamp when the auth user record was created.
     */
    @Schema(description = "Date when auth user was created", example = "2025-08-01T10:30:00")
    private LocalDateTime createdAt;

    /**
     * Timestamp when the auth user record was last updated.
     */
    @Schema(description = "Date when auth user was last updated", example = "2025-08-02T14:45:00")
    private LocalDateTime updatedAt;

}
