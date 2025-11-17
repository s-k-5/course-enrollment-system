package com.sandeep.courseenrollment.mapper;

import com.sandeep.courseenrollment.dto.instructor.InstructorRequestDTO;
import com.sandeep.courseenrollment.dto.instructor.InstructorResponseDTO;
import com.sandeep.courseenrollment.entity.Instructor;
import com.sandeep.courseenrollment.entity.AuthUser;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

/**
 * Utility class for mapping between {@link Instructor} entity and related DTOs.
 * Provides static methods for converting between entity and data transfer objects.
 * Contains static mapping methods to ensure clean separation of layers.
 * This class cannot be instantiated.
 */
@Slf4j
@Hidden
public class InstructorMapper
{

    /**
     * Private constructor to prevent instantiation of this utility class.
     *
     * @throws UnsupportedOperationException if instantiation is attempted
     */
    private InstructorMapper()
    {
        throw new UnsupportedOperationException("Utility class - cannot be instantiated");
    }

    /**
     * Converts an {@link Instructor} entity to {@link InstructorResponseDTO}.
     * Validates input parameters and logs the mapping process.
     *
     * @param instructor Instructor entity to convert, must not be null
     * @return InstructorResponseDTO containing instructor details
     * @throws NullPointerException if instructor, authUser, or role is null
     */
    public static InstructorResponseDTO toDTO(Instructor instructor)
    {
        Objects.requireNonNull(instructor, "Instructor entity must not be null");
        Objects.requireNonNull(instructor.getAuthUser(), "Instructor authUser must not be null");
        Objects.requireNonNull(instructor.getAuthUser().getRole(), "Instructor role must not be null");

        log.debug("Mapping Instructor entity to InstructorResponseDTO for instructor id: {}", instructor.getInstructorId());

        try {
            AuthUser authUser = instructor.getAuthUser();

            return InstructorResponseDTO.builder()
                    .instructorId(instructor.getInstructorId())
                    .name(instructor.getName())
                    .mobile(instructor.getMobile())
                    .email(instructor.getEmail())
                    .specialization(instructor.getSpecialization())
                    .joiningDate(instructor.getJoiningDate())
                    .username(authUser.getUserName())
                    .role(authUser.getRole().getRoleName().name())
                    .instructorStatus(instructor.getStatus())
                    .createdAt(instructor.getCreatedAt())
                    .updatedAt(instructor.getUpdatedAt())
                    .build();
        } catch (Exception e) {
            log.error("Failed to map Instructor to DTO for instructorId: {}", instructor.getInstructorId(), e);
            throw new IllegalArgumentException("Failed to create InstructorResponseDTO", e);
        }
    }

    /**
     * Converts an {@link InstructorRequestDTO} to an {@link Instructor} entity.
     * Validates input parameter and logs the mapping process.
     *
     * @param dto InstructorRequestDTO to convert, must not be null
     * @return Instructor entity with mapped properties
     * @throws NullPointerException if dto is null
     */
    public static Instructor toEntity(InstructorRequestDTO dto)
    {
        Objects.requireNonNull(dto, "InstructorRequestDTO must not be null");

        log.debug("Mapping InstructorRequestDTO to Instructor entity for name: {}", dto.getName());

        try {
            return Instructor.builder()
                    .name(dto.getName())
                    .mobile(dto.getMobile())
                    .email(dto.getEmail())
                    .specialization(dto.getSpecialization())
                    .build();
        } catch (Exception e) {
            log.error("Failed to map InstructorRequestDTO to entity for name: {}", dto.getName(), e);
            throw new IllegalArgumentException("Failed to create Instructor entity", e);
        }
    }

}
