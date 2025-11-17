package com.sandeep.courseenrollment.service;

import com.sandeep.courseenrollment.dto.common.PageRequestDTO;
import com.sandeep.courseenrollment.dto.common.PagedResponseDTO;
import com.sandeep.courseenrollment.dto.student.StudentRequestDTO;
import com.sandeep.courseenrollment.dto.student.StudentResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Service interface for managing Student entities.
 * <p>
 * Responsibilities include retrieving, updating, and listing students.
 * Production-grade implementations should include logging, validation, and error handling.
 * </p>
 */
public interface StudentService {

    /**
     * Retrieves a student by ID.
     * <p>
     * Logs the request and throws ResourceNotFoundException if the student does not exist.
     * </p>
     *
     * @param studentId the unique ID of the student; must not be blank
     * @return {@link StudentResponseDTO} containing student data and audit info
     */
    @Operation(summary = "Get student by ID", description = "Retrieves a student by their unique ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    StudentResponseDTO getStudentByStudentId(@NotBlank String studentId);

    /**
     * Retrieves all students with pagination support.
     * <p>
     * Logs request metadata such as page number and size.
     * </p>
     *
     * @param pageReq pagination and sorting parameters; must not be null
     * @return {@link PagedResponseDTO} containing a page of {@link StudentResponseDTO}
     */
    @Operation(summary = "Get all students with pagination", description = "Retrieves all students using pagination and sorting parameters")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Students retrieved successfully")
    })
    PagedResponseDTO<StudentResponseDTO> getAllStudents(@NotNull @Valid PageRequestDTO pageReq);

    /**
     * Updates an existing student by ID.
     * <p>
     * Logs before and after update. Validates input fields.
     * Throws ResourceNotFoundException if student does not exist.
     * </p>
     *
     * @param studentId  the unique ID of the student to update; must not be blank
     * @param requestDTO DTO containing updated student fields; must be valid
     * @return {@link StudentResponseDTO} containing updated student data and audit info
     */
    @Operation(summary = "Update student by ID", description = "Updates student details for the specified student ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student updated successfully"),
            @ApiResponse(responseCode = "404", description = "Student not found"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    StudentResponseDTO updateStudent(@NotBlank String studentId, @NotNull @Valid StudentRequestDTO requestDTO);

    /**
     * Retrieves a student by mobile number.
     * <p>
     * Validates mobile format. Logs retrieval attempts.
     * </p>
     *
     * @param mobile student mobile number; must not be blank
     * @return {@link StudentResponseDTO} containing student data and audit info
     */
    @Operation(summary = "Get student by mobile number", description = "Retrieves a student using their mobile number")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Student not found"),
            @ApiResponse(responseCode = "400", description = "Invalid mobile number format")
    })
    StudentResponseDTO getStudentByMobile(@NotBlank String mobile);

    /**
     * Retrieves a student by email.
     * <p>
     * Validates email format. Logs retrieval attempts.
     * </p>
     *
     * @param email student email; must not be blank and must follow valid email format
     * @return {@link StudentResponseDTO} containing student data and audit info
     */
    @Operation(summary = "Get student by email", description = "Retrieves a student using their email address")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Student not found"),
            @ApiResponse(responseCode = "400", description = "Invalid email format")
    })
    StudentResponseDTO getStudentByEmail(@NotBlank String email);

}
