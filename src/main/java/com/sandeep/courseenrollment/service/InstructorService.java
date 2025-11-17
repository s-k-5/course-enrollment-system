package com.sandeep.courseenrollment.service;

import com.sandeep.courseenrollment.dto.common.PageRequestDTO;
import com.sandeep.courseenrollment.dto.common.PagedResponseDTO;
import com.sandeep.courseenrollment.dto.instructor.InstructorRequestDTO;
import com.sandeep.courseenrollment.dto.instructor.InstructorResponseDTO;
import com.sandeep.courseenrollment.exception.ResourceNotFoundException;
import jakarta.validation.ValidationException;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Service interface for managing Instructor entities.
 * Provides operations for retrieving, updating, and listing instructors.
 * <p>
 * Production-grade considerations:
 * - Method-level validation using {@link jakarta.validation.Valid} for input DTOs
 * - Logging should be applied at implementation layer for entry/exit and exceptions
 * - Swagger {@link Operation} annotations added for documentation
 * </p>
 */
@Tag(name = "Instructor Service", description = "Operations related to Instructor management")
public interface InstructorService
{

    /**
     * Retrieves an instructor by their unique ID.
     *
     * @param instructorId unique identifier of the instructor
     * @return {@link InstructorResponseDTO} containing instructor details and audit info
     * @throws ResourceNotFoundException if instructor does not exist
     */
    @Operation(summary = "Get Instructor by ID", description = "Fetches instructor details by instructor ID")
    InstructorResponseDTO getInstructorById(String instructorId);

    /**
     * Retrieves all instructors with pagination support.
     *
     * @param pageReq {@link PageRequestDTO} containing page number, size, and sorting info
     * @return {@link PagedResponseDTO} of {@link InstructorResponseDTO} containing paginated results
     */
    @Operation(summary = "Get all instructors", description = "Fetches paginated list of all instructors")
    PagedResponseDTO<InstructorResponseDTO> getAllInstructors(@Valid PageRequestDTO pageReq);

    /**
     * Updates an existing instructor identified by instructorId.
     *
     * @param instructorId unique identifier of the instructor to update
     * @param requestDTO   {@link InstructorRequestDTO} containing updated fields; must be valid
     * @return {@link InstructorResponseDTO} updated instructor details with audit info
     * @throws ResourceNotFoundException if instructor does not exist
     * @throws ValidationException       if input DTO fails validation
     */
    @Operation(summary = "Update Instructor", description = "Updates instructor details for a given instructor ID")
    InstructorResponseDTO updateInstructor(String instructorId, @Valid InstructorRequestDTO requestDTO);

    /**
     * Retrieves an instructor using their registered mobile number.
     *
     * @param mobile unique mobile number of the instructor
     * @return {@link InstructorResponseDTO} containing instructor details
     * @throws ResourceNotFoundException if instructor with the mobile number does not exist
     */
    @Operation(summary = "Get Instructor by Mobile", description = "Fetches instructor details by mobile number")
    InstructorResponseDTO getInstructorByMobile(String mobile);

    /**
     * Retrieves an instructor using their registered email.
     *
     * @param email email address of the instructor
     * @return {@link InstructorResponseDTO} containing instructor details
     * @throws ResourceNotFoundException if instructor with the email does not exist
     */
    @Operation(summary = "Get Instructor by Email", description = "Fetches instructor details by email address")
    InstructorResponseDTO getInstructorByEmail(String email);

}
