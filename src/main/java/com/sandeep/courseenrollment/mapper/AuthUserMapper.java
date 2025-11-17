package com.sandeep.courseenrollment.mapper;

import com.sandeep.courseenrollment.dto.auth.AuthUserRequestDTO;
import com.sandeep.courseenrollment.dto.auth.AuthUserResponseDTO;
import com.sandeep.courseenrollment.entity.AuthUser;
import com.sandeep.courseenrollment.entity.Role;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

/**
 * Utility class for mapping between {@link AuthUser} entity and related DTOs.
 * Provides static methods for converting between entity and data transfer objects.
 * This class cannot be instantiated.
 */
@Slf4j
public class AuthUserMapper
{

    /**
     * Private constructor to prevent instantiation of this utility class.
     *
     * @throws UnsupportedOperationException if instantiation is attempted
     */
    private AuthUserMapper()
    {
        throw new UnsupportedOperationException("Utility class - cannot be instantiated");
    }

    /**
     * Converts {@link AuthUserRequestDTO} to {@link AuthUser} entity.
     * Validates input parameters and logs the mapping process.
     *
     * @param dto  the AuthUserRequestDTO to convert, must not be null
     * @param role the Role entity to associate, must not be null
     * @return the mapped AuthUser entity
     * @throws NullPointerException if either dto or role is null
     */
    public static AuthUser toEntity(AuthUserRequestDTO dto, Role role)
    {
        Objects.requireNonNull(dto, "UserRequestDTO must not be null");
        Objects.requireNonNull(role, "Role must not be null");
        log.debug("Mapping UserRequestDTO to User entity for userName: {}", dto.getUserName());

        try {
            return AuthUser.builder()
                    .userName(dto.getUserName())
                    .password(dto.getPassword())
                    .authUserStatus(dto.getAuthUserStatus())
                    .role(role)
                    .build();
        } catch (Exception e) {
            log.error("Failed to map AuthUserRequestDTO to entity for userName: {}", dto.getUserName(), e);
            throw new IllegalArgumentException("Failed to create AuthUser entity", e);
        }
    }

    /**
     * Converts {@link AuthUser} entity to {@link AuthUserResponseDTO}.
     * Validates input parameter and logs the mapping process.
     *
     * @param authUser the AuthUser entity to convert, must not be null
     * @return the mapped AuthUserResponseDTO
     * @throws NullPointerException if authUser is null
     */
    public static AuthUserResponseDTO toDTO(AuthUser authUser)
    {
        Objects.requireNonNull(authUser, "User entity must not be null");

        log.debug("Mapping User entity to UserResponseDTO for userName: {}", authUser.getUserName());

        try {
            return AuthUserResponseDTO.builder()
                    .userName(authUser.getUserName())
                    .authUserStatus(authUser.getAuthUserStatus())
                    .roleName(authUser.getRole().getRoleName())
                    .createdAt(authUser.getCreatedAt())
                    .updatedAt(authUser.getUpdatedAt())
                    .build();
        } catch (Exception e) {
            log.error("Failed to map AuthUser to DTO for userName: {}", authUser.getUserName(), e);
            throw new IllegalArgumentException("Failed to create AuthUserResponseDTO", e);
        }
    }

}
