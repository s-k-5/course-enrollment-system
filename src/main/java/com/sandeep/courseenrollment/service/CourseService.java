package com.sandeep.courseenrollment.service;

import com.sandeep.courseenrollment.dto.common.PageRequestDTO;
import com.sandeep.courseenrollment.dto.common.PagedResponseDTO;
import com.sandeep.courseenrollment.dto.course.CourseRequestDTO;
import com.sandeep.courseenrollment.dto.course.CourseResponseDTO;
import com.sandeep.courseenrollment.dto.general.ResponseDTO;
import com.sandeep.courseenrollment.dto.instructor.InstructorResponseDTO;
import com.sandeep.courseenrollment.dto.student.StudentResponseDTO;
import org.springframework.security.core.Authentication;

import java.math.BigDecimal;

/**
 * Service interface for managing Courses in the Course Enrollment System.
 * <p>
 * Responsibilities:
 * - Create, read, update, delete (CRUD) courses
 * - Manage course status (start/complete)
 * - Search and filter courses by title, duration, fee
 * - Retrieve students enrolled and instructor details
 * <p>
 * Production-grade considerations:
 * - Implement input validation (non-null, valid ID formats, positive numbers)
 * - Implement logging at entry/exit of each service method
 * - Throw appropriate exceptions (ResourceNotFoundException, ValidationException)
 * - All paginated methods support PageRequestDTO and return PagedResponseDTO
 */
public interface CourseService
{

    /**
     * Registers a new course in the system.
     * <p>
     * Validate courseRequestDTO fields (title, duration, fee, instructorId).
     * Log course creation attempt.
     *
     * @param requestDTO     Course creation data; must not be null
     * @param authentication Auth context of current user; must be instructor/admin
     * @return CourseResponseDTO with generated courseId and audit info
     */
    CourseResponseDTO createCourse(CourseRequestDTO requestDTO, Authentication authentication);


    /**
     * Marks a course as started.
     * Validates course exists and status can transition.
     *
     * @param courseId unique 10-digit course ID; must exist
     * @return updated CourseResponseDTO
     */
    CourseResponseDTO startCourse(String courseId);

    /**
     * Marks a course as completed.
     * Validates course exists and status can transition.
     *
     * @param courseId unique 10-digit course ID; must exist
     * @return updated CourseResponseDTO
     */
    CourseResponseDTO completeCourse(String courseId);


    /**
     * Retrieves course details by unique course ID.
     * <p>
     * Logs retrieval attempt and throws ResourceNotFoundException if course does not exist.
     *
     * @param courseId 10-digit course ID; must not be blank
     * @return CourseResponseDTO with course details
     */
    CourseResponseDTO getCourseByCourseId(String courseId);

    /**
     * Retrieves all courses with pagination.
     * <p>
     * Logs query and validates PageRequestDTO parameters.
     *
     * @param pageReq pagination request
     * @return PagedResponseDTO containing CourseResponseDTOs
     */
    PagedResponseDTO<CourseResponseDTO> getAllCourses(PageRequestDTO pageReq);


    /**
     * Searches courses by partial or full title (case-insensitive).
     * Validates non-null title parameter.
     *
     * @param title   keyword in title; must not be blank
     * @param pageReq pagination request
     * @return PagedResponseDTO containing matching courses
     */
    PagedResponseDTO<CourseResponseDTO> searchByTitle(String title, PageRequestDTO pageReq);

    /**
     * Fetches a single course by its exact title.
     * Typically used for uniqueness checks or direct retrieval.
     *
     * @param title exact course title; must not be blank
     * @return CourseResponseDTO
     */
    CourseResponseDTO getCourseByTitle(String title);

    /**
     * Finds courses by exact duration in hours.
     * Validates duration is non-null and positive.
     *
     * @param duration duration in hours
     * @param pageReq  pagination request
     * @return PagedResponseDTO containing matching courses
     */
    PagedResponseDTO<CourseResponseDTO> findByDuration(BigDecimal duration, PageRequestDTO pageReq);

    /**
     * Finds courses within a specific fee range.
     * Validates min <= max and both are non-null.
     *
     * @param min     minimum fee
     * @param max     maximum fee
     * @param pageReq pagination request
     * @return PagedResponseDTO containing matching courses
     */
    PagedResponseDTO<CourseResponseDTO> findByFeeRange(BigDecimal min, BigDecimal max, PageRequestDTO pageReq);

    /**
     * Retrieves all courses taught by a specific instructor.
     * Validates instructorId is non-null and exists.
     *
     * @param instructorId unique instructor ID
     * @param pageReq      pagination parameters
     * @return PagedResponseDTO containing CourseResponseDTOs
     */
    PagedResponseDTO<CourseResponseDTO> getCoursesByInstructorId(String instructorId, PageRequestDTO pageReq);

    /**
     * Updates an existing course by ID.
     * Validates course exists and requestDTO fields.
     *
     * @param courseId   unique course ID
     * @param requestDTO updated course data
     * @return updated CourseResponseDTO
     */
    CourseResponseDTO updateCourse(String courseId, CourseRequestDTO requestDTO);

    /**
     * Deletes a course by its unique courseId.
     *
     * @param courseId course ID
     * @return ResponseDTO with status message
     */
    ResponseDTO deleteCourse(String courseId);

    /**
     * Retrieves all students enrolled in a specific course with pagination.
     *
     * @param courseId unique course ID
     * @param pageReq  pagination parameters
     * @return PagedResponseDTO containing StudentResponseDTOs
     */
    PagedResponseDTO<StudentResponseDTO> getStudentsByCourseId(String courseId, PageRequestDTO pageReq);

    /**
     * Retrieves the instructor for a specific course (Admin only).
     * Validates course existence.
     *
     * @param courseId the course ID
     * @return InstructorResponseDTO containing instructor details
     */
    InstructorResponseDTO getInstructorByCourseId(String courseId);


}
