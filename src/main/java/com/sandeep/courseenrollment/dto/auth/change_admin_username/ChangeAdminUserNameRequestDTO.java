package com.sandeep.courseenrollment.dto.auth.change_admin_username;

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
public class ChangeAdminUserNameRequestDTO
{

    @Schema(description = "Unique username of the user", example = "1234567890")
    @NotBlank(message = "Username must not be blank!")
    @Size(min = 5, max = 10, message = "userName Must be 5-10 Chars!")
    private String userName;

    @Schema(description = "Current password", example = "Old@123")
    @NotBlank(message = "Old password must not be blank")
    @Size(min = 8, max = 16, message = "password Must be 8-16 Chars!")
    private String password;

    @Schema(description = "New userName", example = "Admin123")
    @NotBlank(message = "New userName must not be blank")
    @Size(min = 5, max = 10, message = "newUserName Must be 5-10 Chars!")
    private String newUserName;

}
