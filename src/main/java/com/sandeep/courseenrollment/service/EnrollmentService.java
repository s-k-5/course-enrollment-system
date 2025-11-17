package com.sandeep.courseenrollment.service;

import com.sandeep.courseenrollment.dto.common.PageRequestDTO;
import com.sandeep.courseenrollment.dto.common.PagedResponseDTO;
import com.sandeep.courseenrollment.dto.course.CourseResponseDTO;
import com.sandeep.courseenrollment.dto.general.ResponseDTO;
import com.sandeep.courseenrollment.dto.enrollment.EnrollmentRequestDTO;
import com.sandeep.courseenrollment.dto.enrollment.EnrollmentResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;

/**
 * EnrollmentService handles all enrollment-related business operations
 * including enrolling students, fetching enrollment information, and
 * validating instructor-course assignments.
 *
 * <p>All methods are designed for production-grade usage, ensuring proper
 * validation and supporting pagination for large datasets.</p>
 *
 * <p>Logging should be implemented in the concrete implementation for
 * tracking requests, errors, and system events.</p>
 */
@Tag(name = "Enrollment Service", description = "Operations related to student enrollments in courses")
public interface EnrollmentService
{

    /**
     * Enroll a student in a course.
     *
     * @param requestDTO     enrollment request data (validated)
     * @param authentication currently logged-in user info
     * @return enrollment response data
     */
    @Operation(summary = "Enroll a student in a course", description = "Enrolls a student into a course and returns the enrollment details")
    EnrollmentResponseDTO enrollStudent(@Valid EnrollmentRequestDTO requestDTO, Authentication authentication);

    /**
     * Get enrollment details by enrollment ID.
     *
     * @param enrollmentId unique enrollment ID
     * @return enrollment response data
     */
    @Operation(summary = "Get enrollment by ID", description = "Fetches the enrollment details for the given enrollment ID")
    EnrollmentResponseDTO getByEnrollmentId(String enrollmentId);

    /**
     * Get all enrollments with pagination.
     *
     * @param pageReq pagination parameters
     * @return paged response of enrollment details
     */
    @Operation(summary = "Get all enrollments", description = "Fetches all enrollments with pagination support")
    PagedResponseDTO<EnrollmentResponseDTO> getAllEnrollments(@Valid PageRequestDTO pageReq);

    /**
     * Get all enrollments by student ID with pagination.
     *
     * @param studentId unique student ID
     * @param pageReq   pagination parameters
     * @return paged response of enrollment details for the student
     */
    @Operation(summary = "Get enrollments by student ID", description = "Fetches all enrollments for a given student with pagination support")
    PagedResponseDTO<EnrollmentResponseDTO> getByStudentId(String studentId, @Valid PageRequestDTO pageReq);

    /**
     * Get all enrollments by course ID with pagination.
     *
     * @param courseId unique course ID
     * @param pageReq  pagination parameters
     * @return paged response of enrollment details for the course
     */
    @Operation(summary = "Get enrollments by course ID", description = "Fetches all enrollments for a given course with pagination support")
    PagedResponseDTO<EnrollmentResponseDTO> getByCourseId(String courseId, @Valid PageRequestDTO pageReq);

    /**
     * Withdraw (delete) an enrollment by enrollment ID.
     *
     * @param enrollmentId unique enrollment ID
     * @return response indicating success or failure
     */
    @Operation(summary = "Withdraw enrollment", description = "Deletes an enrollment record by enrollment ID")
    ResponseDTO withdrawEnrollment(String enrollmentId);

    /**
     * Checks if a given instructor is assigned to a specific course.
     *
     * @param instructorId unique instructor ID
     * @param courseId     unique course ID
     * @return true if the instructor teaches the course, false otherwise
     */
    @Operation(summary = "Validate instructor-course assignment", description = "Checks whether the specified instructor is assigned to the specified course")
    boolean isInstructorOfCourse(String instructorId, String courseId);

    /**
     * Retrieves all courses a student is enrolled in with pagination support.
     *
     * @param studentId unique student ID
     * @param pageReq   pagination parameters
     * @return paged response containing course details
     */
    @Operation(summary = "Get courses by student ID", description = "Fetches all courses a student is enrolled in with pagination support")
    PagedResponseDTO<CourseResponseDTO> getCoursesByStudentId(String studentId, @Valid PageRequestDTO pageReq);

}
