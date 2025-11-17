package com.sandeep.courseenrollment.mapper;

import com.sandeep.courseenrollment.dto.student.StudentRequestDTO;
import com.sandeep.courseenrollment.dto.student.StudentResponseDTO;
import com.sandeep.courseenrollment.entity.Student;
import com.sandeep.courseenrollment.entity.AuthUser;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

/**
 * Utility class for mapping between {@link Student} entity and related DTOs.
 * Provides static methods for converting between entity and data transfer objects.
 * Contains static mapping methods to ensure clean separation of layers.
 * This class cannot be instantiated.
 */
@Slf4j
@Hidden
public class StudentMapper
{

    /**
     * Private constructor to prevent instantiation of this utility class.
     *
     * @throws UnsupportedOperationException if instantiation is attempted
     */
    private StudentMapper()
    {
        throw new UnsupportedOperationException("Utility class - cannot be instantiated");
    }

    /**
     * Converts a {@link Student} entity to {@link StudentResponseDTO}.
     * Validates input parameters and logs the mapping process.
     *
     * @param student Student entity to convert, must not be null
     * @return StudentResponseDTO containing student details
     * @throws NullPointerException if student, authUser, or role is null
     */
    public static StudentResponseDTO toDTO(Student student)
    {
        Objects.requireNonNull(student, "Student entity must not be null");
        Objects.requireNonNull(student.getAuthUser(), "Student authUser must not be null");
        Objects.requireNonNull(student.getAuthUser().getRole(), "Student role must not be null");

        log.debug("Mapping Student entity to StudentResponseDTO for student id: {}", student.getStudentId());

        try {
            AuthUser authUser = student.getAuthUser();

            return StudentResponseDTO.builder()
                    .studentId(student.getStudentId())
                    .name(student.getName())
                    .mobile(student.getMobile())
                    .email(student.getEmail())
                    .dob(student.getDob())
                    .username(authUser.getUserName())
                    .role(authUser.getRole().getRoleName().name())
                    .studentStatus(student.getStatus())
                    .createdAt(student.getCreatedAt())
                    .updatedAt(student.getUpdatedAt())
                    .build();
        } catch (Exception e) {
            log.error("Failed to map Student to DTO for studentId: {}", student.getStudentId(), e);
            throw new IllegalArgumentException("Failed to create StudentResponseDTO", e);
        }
    }

    /**
     * Converts a {@link StudentRequestDTO} to a {@link Student} entity.
     * Validates input parameter and logs the mapping process.
     *
     * @param dto StudentRequestDTO to convert, must not be null
     * @return Student entity with mapped properties
     * @throws NullPointerException if dto is null
     */
    public static Student toEntity(StudentRequestDTO dto)
    {
        Objects.requireNonNull(dto, "StudentRequestDTO must not be null");

        log.debug("Mapping StudentRequestDTO to Student entity for name: {}", dto.getName());

        try {
            return Student.builder()
                    .name(dto.getName())
                    .mobile(dto.getMobile())
                    .email(dto.getEmail())
                    .dob(dto.getDob())
                    .build();
        } catch (Exception e) {
            log.error("Failed to map StudentRequestDTO to entity for name: {}", dto.getName(), e);
            throw new IllegalArgumentException("Failed to create Student entity", e);
        }
    }

}
