package com.sandeep.courseenrollment.dto.auth.user_login;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for authentication request containing username and password.
 * Validates that username and password are not blank.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "AuthRequestDTO", description = "Request object for user authentication")
public class LoginRequestDTO
{

    /**
     * UserName of Auth-User
     */
    @Schema(description = "Unique UserName of Auth-User", example = "User456780")
    @NotBlank(message = "UserName of Auth-User Must NOT be Blank!")
    @Size(min = 5, max = 10, message = "userName Must be 5-10 Chars!")
    private String userName;

    /**
     * Password of Auth-User for Authentication
     */
    @Schema(description = "Password of Auth-User", example = "GJS@783")
    @NotBlank(message = "Password Must Not be Blank")
    @Size(min = 8, max = 16, message = "password Must be 8-16 Chars!")
    private String password;

}