package com.sandeep.courseenrollment.dto.auth.change_password;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request payload for changing a user's password.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request payload for changing user password")
public class ChangePasswordRequestDTO
{

    @Schema(description = "Unique username of the user", example = "1234567890")
    @NotBlank(message = "Username must not be blank!")
    @Size(min = 5, max = 10, message = "userName Must be 5-10 Chars!")
    private String userName;

    @Schema(description = "Current password", example = "Old@123")
    @NotBlank(message = "Old password must not be blank")
    @Size(min = 8, max = 16, message = "old password Must be 8-16 Chars!")
    private String oldPassword;

    @Schema(description = "New password", example = "Secure@123")
    @NotBlank(message = "New password must not be blank")
    @Size(min = 8, max = 16, message = "new password Must be 8-16 Chars!")
    private String newPassword;

}
