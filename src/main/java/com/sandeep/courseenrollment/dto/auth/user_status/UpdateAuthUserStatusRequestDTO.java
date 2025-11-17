package com.sandeep.courseenrollment.dto.auth.user_status;

import com.sandeep.courseenrollment.enums.AuthUserStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAuthUserStatusRequestDTO
{

    @NotBlank(message = "Username is required")
    private String userName;

    @NotNull(message = "Status is required")
    private AuthUserStatus status;
}