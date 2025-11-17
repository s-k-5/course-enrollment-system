package com.sandeep.courseenrollment.controller;

import com.sandeep.courseenrollment.dto.common.PageRequestDTO;
import com.sandeep.courseenrollment.dto.common.PagedResponseDTO;
import com.sandeep.courseenrollment.dto.general.ResponseDTO;
import com.sandeep.courseenrollment.dto.enrollment.EnrollmentRequestDTO;
import com.sandeep.courseenrollment.dto.enrollment.EnrollmentResponseDTO;
import com.sandeep.courseenrollment.dto.general.ErrorResponseDTO;
import com.sandeep.courseenrollment.service.EnrollmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for managing enrollment-related operations in the Course Enrollment System.
 * <p>
 * This controller provides endpoints to enroll students into courses, retrieve enrollment details,
 * and manage enrollments. All core business logic is delegated to the
 * {@link EnrollmentService} layer.
 * <p>
 * Supported operations:
 * <ul>
 * <li>Create a new student enrollment</li>
 * <li>Retrieve enrollment details by unique enrollment ID</li>
 * <li>Retrieve all enrollments with pagination (Admin only)</li>
 * <li>Retrieve all enrollments for a specific student</li>
 * <li>Retrieve all enrollments for a specific course (Admin only)</li>
 * <li>Withdraw (soft-delete) an enrollment</li>
 * </ul>
 * <p>
 * All endpoints are available under the base path: <b>/api/enrollments</b>
 *
 * <p>
 * This controller uses standard DTOs for request and response bodies,
 * and returns consistent API responses.
 * <p>Security Rules:
 * <ul>
 * <li><b>STUDENT</b> can only manage their own enrollments.</li>
 * <li><b>ADMIN</b> can access all enrollments.</li>
 * </ul>
 *
 */

@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
@Slf4j
@Validated
@Tag(name = "Enrollment APIs", description = "Operations related to Course Enrollments")
public class EnrollmentController
{

    private final EnrollmentService enrollmentService;

    /**
     * Enrolls a student in a course.
     * <p>
     * This endpoint handles the creation of a new enrollment record. It validates the request payload
     * and ensures that a student can only enroll themselves.
     *
     * @param requestDTO     the enrollment request payload containing student and course IDs.
     * @param authentication the Spring Security Authentication object for principal information.
     * @return a {@link ResponseEntity} containing the created {@link EnrollmentResponseDTO}.
     * @throws AccessDeniedException if a student attempts to enroll another student.
     */
    @Operation(summary = "Enroll a student in a course", description = "Creates a new enrollment for a student in a specified course. The student must be authenticated and can only enroll themselves.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Enrollment successful",
                    content = @Content(schema = @Schema(implementation = EnrollmentResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request payload or student/course already enrolled",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "403", description = "Access denied: student attempted to enroll someone else",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Student or Course not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PostMapping
    @PreAuthorize("hasRole('STUDENT') or hasRole('ADMIN')")
    public ResponseEntity<EnrollmentResponseDTO> enrollStudent(
            @Valid @RequestBody EnrollmentRequestDTO requestDTO,
            Authentication authentication)
    {
        log.info("API Call: request to enroll student {} in course {}. Authenticated user: {}", requestDTO.getStudentId(), requestDTO.getCourseId(), authentication.getName());
        EnrollmentResponseDTO response = enrollmentService.enrollStudent(requestDTO, authentication);
        log.info("API Success: enrolled student with enrollmentId: {}", response.getEnrollmentId());
        return ResponseEntity.ok(response);
    }


    /**
     * Retrieves the details of a single enrollment by its unique ID.
     * <p>
     * This endpoint is accessible to Admins and the specific student who owns the enrollment.
     *
     * @param enrollmentId a unique ID of the enrollment to retrieve.
     * @return a {@link ResponseEntity} containing the {@link EnrollmentResponseDTO} for the requested enrollment.
     */
    @Operation(summary = "Get enrollment by ID", description = "Retrieves a single enrollment record by its unique ID. Accessible to Admins or the student who owns the enrollment.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Enrollment found",
                    content = @Content(schema = @Schema(implementation = EnrollmentResponseDTO.class))),
            @ApiResponse(responseCode = "403", description = "Access denied: student tried to access another student's enrollment",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Enrollment not found with the given ID",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/{enrollmentId}")
    @PreAuthorize("hasRole('ADMIN') or @enrollmentSecurityService.isEnrollOwner(#enrollmentId, authentication)")
    public ResponseEntity<EnrollmentResponseDTO> getEnrollmentById(
            @PathVariable @NotBlank(message = "Enrollment ID cannot be blank") String enrollmentId)
    {
        log.info("API Call: Fetching enrollment with enrollmentId = {}", enrollmentId);
        EnrollmentResponseDTO dto = enrollmentService.getByEnrollmentId(enrollmentId);
        log.info("API Success: Fetched enrollment with enrollmentId = {}", dto.getEnrollmentId());
        return ResponseEntity.ok(dto);
    }

    /**
     * Get all enrollments (paginated).
     *
     * @param pageReq pagination request parameters (page, size, sort)
     * @return paginated list of all enrollments
     */
    @Operation(summary = "Get all enrollments")
    @ApiResponse(responseCode = "200", description = "List of enrollments",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = EnrollmentResponseDTO.class))))
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PagedResponseDTO<EnrollmentResponseDTO>> getAllEnrollments(@Valid @ModelAttribute PageRequestDTO pageReq)
    {
        log.info("API Call: Fetching all enrollments");
        PagedResponseDTO<EnrollmentResponseDTO> enrollments = enrollmentService.getAllEnrollments(pageReq);
        log.info("API Success: fetched {} enrollments (total {}).", enrollments.getContent().size(), enrollments.getTotalElements());
        return ResponseEntity.ok(enrollments);
    }

    /**
     * Get all enrollments for a given student by using student ID.
     *
     * @param studentId unique student ID
     * @return list of enrollments for the given student
     */
    @Operation(summary = "Get all enrollments for a student")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Enrollments found",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = EnrollmentResponseDTO.class))))
    })
    @GetMapping("/student/{studentId}")
    @PreAuthorize("#studentId == authentication.name or hasRole('ADMIN')")
    public ResponseEntity<PagedResponseDTO<EnrollmentResponseDTO>> getEnrollmentsByStudentId(
            @PathVariable String studentId,
            @Valid @ModelAttribute PageRequestDTO pageReq)
    {
        log.info("API Call: Fetching enrollments with studentId = {}", studentId);
        PagedResponseDTO<EnrollmentResponseDTO> enrollments = enrollmentService.getByStudentId(studentId, pageReq);
        log.info("API Success: Fetched enrollments with studentId = {}", enrollments.getContent());
        return ResponseEntity.ok(enrollments);
    }

    /**
     * Get all enrollments for a given course (paginated).
     *
     * @param courseId unique course ID
     * @param pageReq  pagination parameters
     * @return list of enrollments for the course
     */
    @Operation(summary = "Get all enrollments for a course")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Enrollments found",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = EnrollmentResponseDTO.class))))
    })
    @GetMapping("/course/{courseId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PagedResponseDTO<EnrollmentResponseDTO>> getEnrollmentsByCourseId(
            @PathVariable String courseId,
            @Valid @ModelAttribute PageRequestDTO pageReq)
    {
        log.info("API Call: Fetching enrollments with courseId={}", courseId);
        PagedResponseDTO<EnrollmentResponseDTO> enrollments = enrollmentService.getByCourseId(courseId, pageReq);
        log.info("API Success: Fetched enrollments with courseId={}", enrollments.getContent());
        return ResponseEntity.ok(enrollments);
    }

    /**
     * Withdraw (soft-delete) an enrollment.
     *
     * @param enrollmentId unique enrollment ID
     * @return response indicating success
     * @throws AccessDeniedException if student tries to withdraw another student's enrollment
     */
    @Operation(summary = "Delete/Withdraw enrollment by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Enrollment deleted"),
            @ApiResponse(responseCode = "404", description = "Enrollment not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PutMapping("/{enrollmentId}")
    @PreAuthorize("hasRole('ADMIN') or @enrollmentSecurityService.isEnrollOwner(#enrollmentId, authentication)")
    public ResponseEntity<ResponseDTO> withdrawEnrollment(
            @PathVariable String enrollmentId)
    {

        log.info("API Call: Withdraw enrollment with enrollmentId = {}", enrollmentId);
        ResponseDTO responseDTO = enrollmentService.withdrawEnrollment(enrollmentId);
        log.info("API Success: Enrollment withdrawn with enrollmentId = {}", enrollmentId);
        return ResponseEntity.ok(responseDTO);
    }

}
