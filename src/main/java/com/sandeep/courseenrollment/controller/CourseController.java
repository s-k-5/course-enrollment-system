package com.sandeep.courseenrollment.controller;

import com.sandeep.courseenrollment.dto.common.PageRequestDTO;
import com.sandeep.courseenrollment.dto.common.PagedResponseDTO;
import com.sandeep.courseenrollment.dto.general.ErrorResponseDTO;
import com.sandeep.courseenrollment.dto.general.ResponseDTO;
import com.sandeep.courseenrollment.dto.course.CourseRequestDTO;
import com.sandeep.courseenrollment.dto.course.CourseResponseDTO;
import com.sandeep.courseenrollment.dto.instructor.InstructorResponseDTO;
import com.sandeep.courseenrollment.dto.student.StudentResponseDTO;
import com.sandeep.courseenrollment.service.CourseService;
import com.sandeep.courseenrollment.service.EnrollmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * REST controller for managing course-related operations in the Course Enrollment System.
 * <p>
 * This controller provides endpoints to create, retrieve, update, and delete courses,
 * as well as to filter/search courses based on title, duration, and fee range.
 * It delegates all business logic to the {@link CourseService} layer.
 * <p>
 * Supported operations:
 * <ul>
 * <li>Create a new course</li>
 * <li>Update course status (start/complete)</li>
 * <li>Get course by ID, title, instructor, or student</li>
 * <li>List all courses with pagination</li>
 * <li>Search by title, duration, or fee range</li>
 * <li>Update or delete a course</li>
 * <li>Get students enrolled in a course</li>
 * <li>Get instructor for a course</li>
 * </ul>
 * <p>
 * All endpoints are available under the base path: <b>/api/courses</b>
 * Security:
 * - Operations like create, update, delete, start, complete are restricted to ADMIN and/or INSTRUCTOR roles.
 * - Read operations are generally allowed for all roles (STUDENT, INSTRUCTOR, ADMIN) with specific access controls.
 * - Granular access control is implemented using SpEL expressions with `@PreAuthorize`.
 * <p>
 * This class uses Lombok for boilerplate code reduction (`@RequiredArgsConstructor`, `@Slf4j`)
 * and OpenAPI (Swagger) for API documentation (`@Tag`, `@Operation`, `@ApiResponses`).
 *
 */
@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
@Validated
@Slf4j
@Tag(name = "Course Management", description = "CRUD operations and advanced search for courses")
public class CourseController
{

    private final CourseService courseService;
    private final EnrollmentService enrollmentService;

    /**
     * Creates a new course in the system.
     *
     * @param requestDTO     the request body containing course details.
     * @param authentication the authentication object representing the currently logged-in user.
     * @return a {@link ResponseEntity} containing the created course details and a status of 201 (Created).
     */
    @Operation(summary = "Create a new course", description = "Creates a new course. Accessible by INSTRUCTOR and ADMIN.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Course created successfully",
                    content = @Content(schema = @Schema(implementation = CourseResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request data",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')")
    public ResponseEntity<CourseResponseDTO> createCourse(
            @Valid @RequestBody CourseRequestDTO requestDTO,
            Authentication authentication)
    {
        log.info("API Call: Creating course with title = {}", requestDTO.getTitle());
        CourseResponseDTO course = courseService.createCourse(requestDTO, authentication);
        log.info("API Success: Course created with title = {}", course.getTitle());
        return ResponseEntity.ok(course);
    }

    /**
     * Updates the status of a course to "started".
     *
     * @param courseId the unique ID of the course to be started. Must not be blank.
     * @return a {@link ResponseEntity} with the updated course details.
     */
    @Operation(summary = "Start a course", description = "Sets the course status to STARTED. Accessible only by ADMIN.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Course status updated to 'STARTED'",
                    content = @Content(schema = @Schema(implementation = CourseResponseDTO.class))),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Course not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PutMapping("/start/{courseId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CourseResponseDTO> startCourse(
            @Parameter(description = "Course ID", example = "COURSE123")
            @PathVariable("courseId") String courseId)
    {
        log.info("API Call: Starting course = {} ", courseId);
        CourseResponseDTO response = courseService.startCourse(courseId);
        log.info("API Success: Course started with details = {}", response);
        return ResponseEntity.ok(response);
    }

    /**
     * Updates the status of a course to "completed".
     *
     * @param courseId the unique ID of the course to be completed. Must not be blank.
     * @return a {@link ResponseEntity} with the updated course details.
     */
    @Operation(summary = "Complete a course", description = "Sets the course status to COMPLETED. Accessible only by ADMIN.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Course status updated to 'COMPLETED'",
                    content = @Content(schema = @Schema(implementation = CourseResponseDTO.class))),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Course not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PutMapping("/complete/{courseId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CourseResponseDTO> completeCourse(
            @Parameter(description = "Course ID", example = "COURSE123")
            @PathVariable("courseId") String courseId)
    {

        log.info("API Call: Completing course = {} ", courseId);
        CourseResponseDTO response = courseService.completeCourse(courseId);
        log.info("API Success: Course completed with details = {}", response);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves a course by its unique course ID.
     *
     * @param courseId the ID of the course to retrieve. Must not be blank.
     * @return a {@link ResponseEntity} containing the course details.
     */
    @Operation(summary = "Get a course by ID", description = "Fetches a single course by its unique identifier.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Course retrieved successfully",
                    content = @Content(schema = @Schema(implementation = CourseResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Course not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/{courseId}")
    @PreAuthorize("hasAnyRole('STUDENT','INSTRUCTOR','ADMIN')")
    public ResponseEntity<CourseResponseDTO> getCourseByCourseId(
            @Parameter(description = "Course ID", example = "101")
            @PathVariable("courseId") String courseId)
    {
        log.info("API Call: Fetching course with courseId = {}", courseId);
        CourseResponseDTO course = courseService.getCourseByCourseId(courseId);
        log.info("API Success: Course retrieved with courseId = {}", course.getCourseId());
        return ResponseEntity.ok(course);
    }

    /**
     * Retrieves all courses with pagination.
     *
     * @param pageRequestDTO pagination request containing page number, size, and sort information.
     * @return a {@link ResponseEntity} containing a paginated list of courses.
     */
    @Operation(summary = "Get all courses with pagination", description = "Fetches a paginated list of all courses available in the system.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Courses retrieved successfully",
                    content = @Content(schema = @Schema(implementation = PagedResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid pagination parameters",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('STUDENT','INSTRUCTOR','ADMIN')")
    public ResponseEntity<PagedResponseDTO<CourseResponseDTO>> getAllCourses(
            @Valid @ModelAttribute PageRequestDTO pageRequestDTO)
    {
        log.info("API Call: Fetching all courses with page request: {}", pageRequestDTO);
        PagedResponseDTO<CourseResponseDTO> page = courseService.getAllCourses(pageRequestDTO);
        log.info("API Success: Fetched page {} of courses with {} total elements.", page.getPageNumber(), page.getTotalElements());
        return ResponseEntity.ok(page);
    }


    /**
     * Get course by exact title.
     * This endpoint is useful when the client wants to retrieve a course by its exact title.
     * Title must match exactly (case-sensitive).
     * <p>
     * Example: /api/courses/title/Java Masterclass
     *
     * @param title the exact course title
     * @return ResponseEntity containing the course details
     */
    @Operation(summary = "Get course by title")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Course fetched successfully",
                    content = @Content(schema = @Schema(implementation = CourseResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Course not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/title/{title}")
    @PreAuthorize("hasAnyRole('STUDENT','INSTRUCTOR','ADMIN')")
    public ResponseEntity<CourseResponseDTO> getCourseByTitle(@PathVariable("title") String title)
    {
        log.info("API Call: Fetching course with title = {}", title);
        CourseResponseDTO courseByTitle = courseService.getCourseByTitle(title);
        log.info("API Success: Course fetched with title = {}", title);
        return ResponseEntity.ok(courseByTitle);
    }

    /**
     * Searches for courses with titles containing a given keyword (case-insensitive) with pagination.
     *
     * @param title   the keyword to search in course titles. Must not be blank.
     * @param pageReq pagination request.
     * @return a {@link ResponseEntity} containing a paginated list of matching courses.
     */
    @Operation(
            summary = "Search courses by title",
            description = "Fetches a paginated list of courses whose titles contain the specified keyword (case-insensitive)."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Courses matching title",
                    content = @Content(schema = @Schema(implementation = PagedResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request or pagination parameters",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "No courses found for given keyword",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/search/{title}")
    @PreAuthorize("hasAnyRole('STUDENT','INSTRUCTOR','ADMIN')")
    public ResponseEntity<PagedResponseDTO<CourseResponseDTO>> searchByTitle(
            @Parameter(description = "Keyword to search in course titles", example = "Java")
            @PathVariable("title") @NotBlank String title,
            @Valid @ModelAttribute PageRequestDTO pageReq)
    {
        log.info("API Call: Searching courses with title containing = {}", title);
        PagedResponseDTO<CourseResponseDTO> response = courseService.searchByTitle(title, pageReq);
        log.info("API Success: Found {} courses matching title keyword '{}'.", response.getContent().size(), title);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves courses by duration with pagination.
     *
     * @param duration course duration in hours. Must be a positive decimal number.
     * @param pageReq  pagination request.
     * @return a {@link ResponseEntity} containing a paginated list of courses.
     */
    @Operation(summary = "Get courses by duration", description = "Fetches a paginated list of courses with the specified duration.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Courses retrieved successfully",
                    content = @Content(schema = @Schema(implementation = PagedResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid duration or pagination parameters",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "No courses found for given duration",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/duration/{duration}")
    @PreAuthorize("hasAnyRole('STUDENT','INSTRUCTOR','ADMIN')")
    public ResponseEntity<PagedResponseDTO<CourseResponseDTO>> getCoursesByDuration(
            @Parameter(description = "Course duration in hours", example = "40")
            @PathVariable("duration") @DecimalMin(value = "0.0", inclusive = false, message = "Duration must be a positive value.") BigDecimal duration,
            @Valid @ModelAttribute PageRequestDTO pageReq)
    {
        log.info("API Call: Fetching courses with duration = {} hours", duration);
        PagedResponseDTO<CourseResponseDTO> response = courseService.findByDuration(duration, pageReq);
        log.info("API Success: Found {} courses with duration {} hours.", response.getContent().size(), duration);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves courses within a specified fee range with pagination.
     *
     * @param minFee  minimum course fee. Must be a non-negative decimal.
     * @param maxFee  maximum course fee. Must be a positive decimal.
     * @param pageReq pagination request.
     * @return a {@link ResponseEntity} containing a paginated list of courses.
     */
    @Operation(
            summary = "Find courses by fee range",
            description = "Fetches a paginated list of courses whose fee falls between the specified minimum and maximum values."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Courses within fee range retrieved successfully",
                    content = @Content(schema = @Schema(implementation = PagedResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid fee range or pagination parameters",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "No courses found in the given fee range",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/fee-range/{minFee}/{maxFee}")
    @PreAuthorize("hasAnyRole('STUDENT','INSTRUCTOR','ADMIN')")
    public ResponseEntity<PagedResponseDTO<CourseResponseDTO>> getCoursesByFeeRange(
            @Parameter(description = "Minimum course fee", example = "1000")
            @PathVariable("minFee") @DecimalMin(value = "0.0", message = "Min fee cannot be negative.") BigDecimal minFee,
            @Parameter(description = "Maximum course fee", example = "5000")
            @PathVariable("maxFee") @DecimalMin(value = "0.0", inclusive = false, message = "Max fee must be a positive value.") BigDecimal maxFee,
            @Valid @ModelAttribute PageRequestDTO pageReq)
    {
        log.info("API Call: Fetching courses with fee between {} and {}", minFee, maxFee);
        PagedResponseDTO<CourseResponseDTO> response = courseService.findByFeeRange(minFee, maxFee, pageReq);
        log.info("API Success: Found {} courses in fee range [{} - {}].", response.getContent().size(), minFee, maxFee);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves all courses created by a specific instructor with pagination.
     *
     * @param instructorId the unique ID of the instructor. Must not be blank.
     * @param pageReq      pagination request.
     * @return a {@link ResponseEntity} containing a paginated list of courses taught by the given instructor.
     */
    @Operation(
            summary = "Get courses by instructor ID",
            description = "Fetches all courses created by the specified instructor. Accessible by ADMIN or the instructor themselves."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Courses retrieved successfully",
                    content = @Content(schema = @Schema(implementation = PagedResponseDTO.class))),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "No courses found for the given instructorId",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/instructors/{instructorId}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('INSTRUCTOR') and #instructorId == authentication.name)")
    public ResponseEntity<PagedResponseDTO<CourseResponseDTO>> getCoursesByInstructorId(
            @Parameter(description = "ID of the instructor", example = "INSTRUCTOR123")
            @PathVariable @NotBlank String instructorId,
            @Valid @ModelAttribute PageRequestDTO pageReq)
    {
        log.info("API Call: Fetching courses with instructorId = {}", instructorId);
        PagedResponseDTO<CourseResponseDTO> response = courseService.getCoursesByInstructorId(instructorId, pageReq);
        log.info("API Success: Found {} courses for instructor with ID {}.", response.getContent().size(), instructorId);
        return ResponseEntity.ok(response);
    }


    /**
     * Retrieves all courses a student is enrolled in with pagination.
     *
     * @param studentId ID of the student. Must not be blank.
     * @param pageReq   pagination details.
     * @return a {@link ResponseEntity} containing a paginated list of courses for the given student.
     */
    @Operation(
            summary = "Get courses by student ID",
            description = "Fetches a paginated list of courses that a student is enrolled in. Accessible by ADMIN or the student themselves."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Courses retrieved successfully",
                    content = @Content(schema = @Schema(implementation = PagedResponseDTO.class))),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "No courses found for the given studentId",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/students/{studentId}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('STUDENT') and #studentId == authentication.name)")
    public ResponseEntity<PagedResponseDTO<CourseResponseDTO>> getCoursesByStudentId(
            @Parameter(description = "ID of the student", example = "STUDENT456")
            @PathVariable @NotBlank String studentId,
            @Valid @ModelAttribute PageRequestDTO pageReq)
    {
        log.info("API Call: Fetching courses with studentId = {}", studentId);
        PagedResponseDTO<CourseResponseDTO> courses = enrollmentService.getCoursesByStudentId(studentId, pageReq);
        log.info("API Success: Courses fetched with studentId = {}", studentId);
        return ResponseEntity.ok(courses);
    }


    /**
     * Updates an existing course by its course ID.
     *
     * @param courseId   the ID of the course to update. Must not be blank.
     * @param requestDTO the updated course data.
     * @return a {@link ResponseEntity} containing the updated course details.
     */
    @Operation(summary = "Update a course by courseId", description = "Updates an existing course. Accessible by ADMIN or the course owner/instructor.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Course updated successfully",
                    content = @Content(schema = @Schema(implementation = CourseResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Course not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PutMapping("/{courseId}")
    @PreAuthorize("hasRole('ADMIN') or @courseSecurityService.isCourseOwner(#courseId, authentication)")
    public ResponseEntity<CourseResponseDTO> updateCourse(
            @Parameter(description = "ID of the course to update", example = "COURSE123")
            @PathVariable @NotBlank String courseId,
            @Valid @RequestBody CourseRequestDTO requestDTO)
    {
        log.info("API Call: Updating course with courseId = {}, data = {}", courseId, requestDTO);
        CourseResponseDTO response = courseService.updateCourse(courseId, requestDTO);
        log.info("API Success: Course with ID {} successfully updated.", response.getCourseId());
        return ResponseEntity.ok(response);
    }

    /**
     * Deletes a course by its unique course ID.
     *
     * @param courseId the ID of the course to delete. Must not be blank.
     * @return a {@link ResponseEntity} with a confirmation response.
     */
    @Operation(summary = "Delete a course by courseId", description = "Deletes a course and all its associated data. Accessible by ADMIN or the course owner/instructor.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Course deleted successfully",
                    content = @Content(schema = @Schema(implementation = ResponseDTO.class))),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Course not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @DeleteMapping("/{courseId}")
    @PreAuthorize("hasRole('ADMIN') or @courseSecurityService.isCourseOwner(#courseId, authentication)")
    public ResponseEntity<ResponseDTO> deleteCourse(
            @Parameter(description = "ID of the course to delete", example = "101")
            @PathVariable("courseId") @NotBlank String courseId)
    {
        log.info("API Call: Deleting course with courseId = {}", courseId);
        ResponseDTO responseDTO = courseService.deleteCourse(courseId);
        log.info("API Success: Course with ID {} successfully deleted.", courseId);
        return ResponseEntity.ok(responseDTO);
    }

    /**
     * Retrieves all students enrolled in a specific course with pagination.
     *
     * @param courseId ID of the course. Must not be blank.
     * @param pageReq  pagination request.
     * @return a {@link ResponseEntity} containing a paginated list of students enrolled in the given course.
     */
    @Operation(
            summary = "Get students by course ID",
            description = "Fetches all students enrolled in a given course. Accessible by ADMIN or the course owner/instructor."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Students retrieved successfully",
                    content = @Content(schema = @Schema(implementation = PagedResponseDTO.class))),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Course not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/{courseId}/students")
    @PreAuthorize("hasRole('ADMIN')") // Todo: Instructor can access own student list enrolled in the course
    public ResponseEntity<PagedResponseDTO<StudentResponseDTO>> getStudentsByCourseId(
            @Parameter(description = "ID of the course", example = "COURSE789")
            @PathVariable @NotBlank String courseId,
            @Valid @ModelAttribute PageRequestDTO pageReq)
    {
        log.info("API Call: Fetching students with courseId = {}", courseId);
        PagedResponseDTO<StudentResponseDTO> response = courseService.getStudentsByCourseId(courseId, pageReq);
        log.info("API Success: Found {} students for course with ID {}.", response.getContent().size(), courseId);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves the instructor details for a specific course.
     *
     * @param courseId ID of the course. Must not be blank.
     * @return a {@link ResponseEntity} containing instructor details.
     */
    @Operation(summary = "Get instructor by course ID", description = "Fetches the details of the instructor for a given course. Accessible by ADMIN or the course owner/instructor.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Instructor retrieved successfully",
                    content = @Content(schema = @Schema(implementation = InstructorResponseDTO.class))),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Course or Instructor not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/{courseId}/instructor")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InstructorResponseDTO> getInstructorByCourseId(
            @Parameter(description = "ID of the course", example = "COURSE123")
            @PathVariable("courseId") @NotBlank String courseId)
    {
        log.info("API Call: Fetching instructor for courseId = {}", courseId);
        InstructorResponseDTO instructor = courseService.getInstructorByCourseId(courseId);
        log.info("API Success: Instructor fetched for course with ID {}.", courseId);
        return ResponseEntity.ok(instructor);
    }

}
