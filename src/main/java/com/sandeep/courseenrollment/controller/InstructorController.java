package com.sandeep.courseenrollment.controller;

import com.sandeep.courseenrollment.dto.common.PageRequestDTO;
import com.sandeep.courseenrollment.dto.common.PagedResponseDTO;
import com.sandeep.courseenrollment.dto.general.ErrorResponseDTO;
import com.sandeep.courseenrollment.dto.instructor.InstructorRequestDTO;
import com.sandeep.courseenrollment.dto.instructor.InstructorResponseDTO;
import com.sandeep.courseenrollment.exception.ResourceAlreadyExistsException;
import com.sandeep.courseenrollment.exception.ResourceNotFoundException;
import com.sandeep.courseenrollment.service.InstructorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for managing instructor-related operations in the Course Enrollment System.
 * <p>
 * This controller provides endpoints for creating, retrieving, updating, and deleting instructors.
 * Business logic is delegated to the {@link InstructorService} layer.
 * <p>
 * Supported operations:
 * <ul>
 *     <li>Create a new instructor</li>
 *     <li>Get instructor by ID, email, or mobile</li>
 *     <li>Get all instructors</li>
 *     <li>Update instructor details</li>
 *     <li>Delete an instructor</li>
 * </ul>
 * <p>
 * All endpoints are available under the base path: <b>/api/instructors</b>
 */
@RestController
@RequestMapping("/api/instructors")
@RequiredArgsConstructor
@Slf4j
@Validated
@Tag(name = "Instructor APIs", description = "Operations related to Instructors")
public class InstructorController
{

    private final InstructorService instructorService;

    /**
     * Get instructor details by unique instructor ID (10-digit).
     * Admin & Instructor themselves can view/update/delete
     *
     * @param instructorId The unique instructor ID.
     * @return The instructor response DTO.
     * @throws ResourceNotFoundException if no instructor is found with the given ID.
     */
    @Operation(summary = "Get instructor by Instructor ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Instructor found",
                    content = @Content(schema = @Schema(implementation = InstructorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Instructor not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/{instructorId}")
    @PreAuthorize("#instructorId == authentication.name or hasRole('ADMIN')")
    public ResponseEntity<InstructorResponseDTO> getInstructorById(@PathVariable String instructorId)
    {
        log.info("API Call: Fetching instructor with instructorId = {}", instructorId);
        InstructorResponseDTO response = instructorService.getInstructorById(instructorId);
        log.info("API Success: Instructor fetched with instructorId = {}", response.getInstructorId());

        return ResponseEntity.ok(response);
    }

    /**
     * Retrieve all instructors with pagination support.
     * Accessible by ADMIN only.
     *
     * @param pageReq Pagination and sorting details.
     * @return Paginated list of instructors.
     */
    @Operation(summary = "Get all instructors", description = "Fetches a paginated list of all instructors present in the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of instructors fetched successfully",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = InstructorResponseDTO.class))))
    })
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PagedResponseDTO<InstructorResponseDTO>> getAllInstructors(@Valid @ModelAttribute PageRequestDTO pageReq)
    {
        log.info("API Call: Fetching all instructors");
        PagedResponseDTO<InstructorResponseDTO> response = instructorService.getAllInstructors(pageReq);
        log.info("API Success: Fetched all instructors");

        return ResponseEntity.ok(response);
    }

    /**
     * Get instructor details by mobile number.
     * Accessible by ADMIN only.
     *
     * @param mobile The mobile number of the instructor.
     * @return The instructor response DTO.
     * @throws ResourceNotFoundException if no instructor is found with the given mobile number.
     */
    @Operation(summary = "Get instructor by Mobile")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Instructor found",
                    content = @Content(schema = @Schema(implementation = InstructorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Instructor not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/by-mobile/{mobile}")
    @PreAuthorize("hasRole('ADMIN') or @instructorSecurityService.isSelfByMobile(authentication, #mobile)")
    public ResponseEntity<InstructorResponseDTO> getInstructorByMobile(
            @Pattern(regexp = "[0-9]{10}", message = "Mobile number must be exactly 10 digits")
            @PathVariable String mobile)
    {
        log.info("API Call: Fetching instructor with mobile = {}", mobile);
        InstructorResponseDTO response = instructorService.getInstructorByMobile(mobile);
        log.info("API Success: Instructor fetched with mobile = {}", mobile);

        return ResponseEntity.ok(response);
    }

    /**
     * Get instructor details by email.
     * Accessible by ADMIN only.
     *
     * @param email The email address of the instructor.
     * @return The instructor response DTO.
     * @throws ResourceNotFoundException if no instructor is found with the given email.
     */
    @Operation(summary = "Get instructor by Email")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Instructor found",
                    content = @Content(schema = @Schema(implementation = InstructorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Instructor not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/by-email/{email}")
    @PreAuthorize("hasRole('ADMIN') or @instructorSecurityService.isSelfByEmail(authentication, #email)")
    public ResponseEntity<InstructorResponseDTO> getInstructorByEmail(
            @Email(message = "Invalid email format")
            @PathVariable String email)
    {
        log.info("API Call: Fetching instructor with email = {}", email);
        InstructorResponseDTO response = instructorService.getInstructorByEmail(email);
        log.info("API Success: Instructor fetched with email = {}", email);

        return ResponseEntity.ok(response);
    }

    /**
     * Update instructor details by instructor ID.
     * Accessible by the instructor themselves or ADMIN.
     *
     * @param instructorId The unique instructor ID.
     * @param requestDTO   Updated instructor request data.
     * @return The updated instructor response DTO.
     * @throws ResourceNotFoundException      if the instructor is not found.
     * @throws ResourceAlreadyExistsException if the updated mobile or email already exists for another instructor.
     */
    @Operation(summary = "Update an existing instructor")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Instructor updated successfully",
                    content = @Content(schema = @Schema(implementation = InstructorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Instructor not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PutMapping("/{instructorId}")
    @PreAuthorize("#instructorId == authentication.name or hasRole('ADMIN')")
    public ResponseEntity<InstructorResponseDTO> updateInstructor(@PathVariable String instructorId, @Valid @RequestBody InstructorRequestDTO requestDTO)
    {
        log.info("API Call: Updating instructor with ID = {}, data = {}", instructorId, requestDTO);
        InstructorResponseDTO updated = instructorService.updateInstructor(instructorId, requestDTO);
        log.info("API Success: Instructor updated with ID = {}", updated);
        return ResponseEntity.ok(updated);
    }

}
