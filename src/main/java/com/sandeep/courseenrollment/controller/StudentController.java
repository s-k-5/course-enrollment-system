package com.sandeep.courseenrollment.controller;

import com.sandeep.courseenrollment.dto.common.PageRequestDTO;
import com.sandeep.courseenrollment.dto.common.PagedResponseDTO;
import com.sandeep.courseenrollment.dto.general.ErrorResponseDTO;
import com.sandeep.courseenrollment.dto.student.StudentRequestDTO;
import com.sandeep.courseenrollment.dto.student.StudentResponseDTO;
import com.sandeep.courseenrollment.service.StudentService;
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
 * REST controller for managing student-related operations in the Course Enrollment System.
 * <p>
 * This controller exposes endpoints for creating, retrieving, updating, and deleting students.
 * It delegates all business logic to the {@link StudentService} layer.
 * <p>
 * Supported operations:
 * <ul>
 *   <li>Create a new student</li>
 *   <li>Get student by ID, email, or mobile</li>
 *   <li>Get all students</li>
 *   <li>Update student details</li>
 *   <li>Delete a student</li>
 * </ul>
 * <p>
 * All endpoints are available under the base path: <b>/api/students</b>
 * Security rules:
 * <ul>
 *   <li>Register: Open for all (no authentication required)</li>
 *   <li>Fetch/Update/Delete by ID: Student (self) or Admin</li>
 *   <li>List, fetch by email/mobile: Admin only</li>
 * </ul>
 *
 */
@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
@Slf4j
@Validated
@Tag(name = "Student APIs", description = "Operations related to Students")
public class StudentController
{

    private final StudentService studentService;

    /**
     * Retrieve a student by their ID.
     * <p></>Student can fetch only their own profile. Admins can fetch any.</p>
     *
     * @param studentId the ID of the student to retrieve
     * @return {@link StudentResponseDTO} with student details if found
     */

    @Operation(summary = "Get student by Student ID",
            description = "Fetch student details using student ID. Accessible to ADMIN or the same student.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Student found",
                    content = @Content(schema = @Schema(implementation = StudentResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Student not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/{studentId}")
    @PreAuthorize("#studentId == authentication.name or hasRole('ADMIN')")
    public ResponseEntity<StudentResponseDTO> getStudentByStudentId(@PathVariable String studentId)
    {
        log.info("API Call: Fetching student with studentId = {}", studentId);
        StudentResponseDTO response = studentService.getStudentByStudentId(studentId);
        log.info("API Success: Student fetched with studentId = {}", studentId);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieve all students (Admin only).
     *
     * @param pageReq pagination and sorting parameters (page, size, sortBy, sortDir)
     * @return {@link PagedResponseDTO} containing list of students with pagination metadata
     */
    @Operation(summary = "Get all students",
            description = "Fetches a paginated list of all students. Accessible only to ADMIN.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of students fetched successfully",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = StudentResponseDTO.class))))
    })
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PagedResponseDTO<StudentResponseDTO>> getAllStudents(
            @Valid @ModelAttribute PageRequestDTO pageReq)
    {
        log.info("API Call: Fetching all students");
        PagedResponseDTO<StudentResponseDTO> response = studentService.getAllStudents(pageReq);
        log.info("API Success: Fetched all students");
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieve a student by their mobile number.
     * Admin or self-user endpoint
     *
     * @param mobile the mobile number of the student (10 digits)
     * @return the student details if found
     */
    @Operation(summary = "Get student by Mobile")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Student found",
                    content = @Content(schema = @Schema(implementation = StudentResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Student not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "403", description = "Access denied",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/by-mobile/{mobile}")
    @PreAuthorize("hasRole('ADMIN') or @studentSecurityService.isSelfByMobile(authentication, #mobile)")
    public ResponseEntity<StudentResponseDTO> getStudentByMobile(
            @Pattern(regexp = "[0-9]{10}", message = "Mobile number must be exactly 10 digits")
            @PathVariable String mobile)
    {

        log.info("API Call: Fetching student with mobile = {}", mobile);
        StudentResponseDTO student = studentService.getStudentByMobile(mobile);
        log.info("API Success: Student fetched with mobile = {}", mobile);
        return ResponseEntity.ok(student);
    }

    /**
     * Retrieve a student by their email address.
     * Admin or self-user endpoint
     *
     * @param email the email address of the student
     * @return the student details if found
     */
    @Operation(summary = "Get student by email")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Student found",
                    content = @Content(schema = @Schema(implementation = StudentResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Student not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "403", description = "Access denied",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/by-email/{email}")
    @PreAuthorize("hasRole('ADMIN') or @studentSecurityService.isSelfByEmail(authentication, #email)")
    public ResponseEntity<StudentResponseDTO> getStudentByEmail(
            @Email(message = "Invalid email format")
            @PathVariable String email)
    {
        log.info("API Call: Fetching student with email = {}", email);
        StudentResponseDTO student = studentService.getStudentByEmail(email);
        log.info("API Success: Student fetched with email = {}", email);
        return ResponseEntity.ok(student);
    }

    /**
     * Update an existing student by ID.
     * <p></>Student can update only their profile, Admin can update all.</p>
     *
     * @param studentId  the ID of the student to update
     * @param requestDTO the updated student details
     * @return the updated student
     */
    @Operation(summary = "Update an existing student")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Student updated successfully",
                    content = @Content(schema = @Schema(implementation = StudentResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Student not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PutMapping("/{studentId}")
    @PreAuthorize("#studentId == authentication.name or hasRole('ADMIN')")
    public ResponseEntity<StudentResponseDTO> updateStudent(@PathVariable String studentId, @Valid @RequestBody StudentRequestDTO requestDTO)
    {
        log.info("API Call: Updating student with studentId = {}, data: {}", studentId, requestDTO);
        StudentResponseDTO updatedStudent = studentService.updateStudent(studentId, requestDTO);
        log.info("API Success: Student updated with studentId = {}", studentId);
        return ResponseEntity.ok(updatedStudent);
    }

}