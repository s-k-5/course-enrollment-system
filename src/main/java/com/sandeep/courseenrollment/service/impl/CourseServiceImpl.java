package com.sandeep.courseenrollment.service.impl;

import com.sandeep.courseenrollment.dto.common.PageRequestDTO;
import com.sandeep.courseenrollment.dto.common.PagedResponseDTO;
import com.sandeep.courseenrollment.dto.general.ResponseDTO;
import com.sandeep.courseenrollment.dto.course.CourseRequestDTO;
import com.sandeep.courseenrollment.dto.course.CourseResponseDTO;
import com.sandeep.courseenrollment.dto.instructor.InstructorResponseDTO;
import com.sandeep.courseenrollment.dto.student.StudentResponseDTO;
import com.sandeep.courseenrollment.entity.Course;
import com.sandeep.courseenrollment.entity.Enrollment;
import com.sandeep.courseenrollment.entity.Instructor;
import com.sandeep.courseenrollment.enums.AuthUserStatus;
import com.sandeep.courseenrollment.enums.CourseStatus;
import com.sandeep.courseenrollment.exception.InvalidUserStateException;
import com.sandeep.courseenrollment.exception.ResourceAlreadyExistsException;
import com.sandeep.courseenrollment.exception.ResourceNotFoundException;
import com.sandeep.courseenrollment.mapper.CourseMapper;
import com.sandeep.courseenrollment.mapper.InstructorMapper;
import com.sandeep.courseenrollment.mapper.StudentMapper;
import com.sandeep.courseenrollment.repository.CourseRepository;
import com.sandeep.courseenrollment.repository.EnrollmentRepository;
import com.sandeep.courseenrollment.repository.InstructorRepository;
import com.sandeep.courseenrollment.service.CourseService;
import com.sandeep.courseenrollment.service.security.CourseSecurityService;
import com.sandeep.courseenrollment.util.PaginationUtil;
import com.sandeep.courseenrollment.util.UniqueIdGeneratorUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Implementation of {@link CourseService}.
 * Handles all business logic related to Course entity including:
 * - Creation of new courses with unique IDs
 * - Retrieval of courses by ID, title, instructor, duration, and fee range
 * - Update and deletion of courses with ownership/admin validation
 * - Searching courses by title
 * - Fetching students enrolled in a course
 * - Validation of instructor existence and course uniqueness
 * - Pagination support for listing courses and enrolled students
 *
 * <p>Uses {@link CourseRepository}, {@link InstructorRepository}, {@link EnrollmentRepository}
 * for database operations, and {@link CourseMapper}, {@link StudentMapper} for DTO conversions.</p>
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class CourseServiceImpl implements CourseService
{

    private final CourseRepository courseRepository;
    private final InstructorRepository instructorRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CourseSecurityService courseSecurityService;

    @Override
    public CourseResponseDTO createCourse(CourseRequestDTO requestDTO, Authentication authentication)
    {
        log.info("Creating new course with title: {}", requestDTO.getTitle());
        if (courseSecurityService.hasInstructorRole(authentication) &&
                !authentication.getName().equals(requestDTO.getInstructorId())) {
            log.warn("Unauthorized Access: Instructor {} tried to create course for {}", authentication.getName(), requestDTO.getInstructorId());
            throw new AccessDeniedException("Invalid InstructorId provided");
        }
        Optional<Course> existingCourse = courseRepository.findByTitleIgnoreCase(requestDTO.getTitle());
        if (existingCourse.isPresent()) {
            log.warn("Course with title already exists: {}", requestDTO.getTitle());
            throw new ResourceAlreadyExistsException("Course with title already exists: " + requestDTO.getTitle());
        }
        Instructor instructor = instructorRepository.findByInstructorId(requestDTO.getInstructorId())
                .orElseThrow(() -> new ResourceNotFoundException("Instructor not found with ID: " + requestDTO.getInstructorId()));
        Course course = CourseMapper.toEntity(requestDTO, instructor);
        course.setCourseId(UniqueIdGeneratorUtil.generateUniqueId());
        course.setCourseStatus(CourseStatus.CREATED);
        Course saved = courseRepository.save(course);
        log.info("Course created with ID: {}", saved.getCourseId());
        return CourseMapper.toDTO(saved);
    }

    @Override
    public CourseResponseDTO startCourse(String courseId)
    {
        log.info("Starting course with ID: {}", courseId);
        Course existingCourse = courseRepository.findByCourseId(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with ID: " + courseId));
        if (existingCourse.getCourseStatus() != CourseStatus.CREATED) {
            log.error("Invalid Course Status, Course Cannot be started");
            throw new InvalidUserStateException("Invalid Course Status, Cannot make it to START");
        }
        existingCourse.setCourseStatus(CourseStatus.IN_PROGRESS);
        Course savedCourse = courseRepository.save(existingCourse);
        log.info("Course started with ID: {}", savedCourse.getCourseId());
        return CourseMapper.toDTO(savedCourse);
    }

    @Override
    public CourseResponseDTO completeCourse(String courseId)
    {
        log.info("Completing course with ID: {}", courseId);
        Course existingCourse = courseRepository.findByCourseId(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with ID: " + courseId));
        if (existingCourse.getCourseStatus() != CourseStatus.IN_PROGRESS) {
            log.warn("Invalid Course Status, Cannot make it to complete");
            throw new InvalidUserStateException("Invalid Course Status, Cannot make it to complete");
        }
        existingCourse.setCourseStatus(CourseStatus.COMPLETED);
        Course savedCourse = courseRepository.save(existingCourse);
        log.info("Course completed with ID: {}", savedCourse.getCourseId());
        return CourseMapper.toDTO(savedCourse);
    }

    @Override
    @Transactional(readOnly = true)
    public CourseResponseDTO getCourseByCourseId(String courseId)
    {
        log.info("Fetching course by ID: {}", courseId);
        Course course = courseRepository.findByCourseId(courseId)
                .orElseThrow(() -> {
                    log.warn("Course not found with ID: {}", courseId);
                    return new ResourceNotFoundException("Course not found with ID: " + courseId);
                });
        log.info("Course fetched with ID: {}", course.getCourseId());
        return CourseMapper.toDTO(course);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponseDTO<CourseResponseDTO> getAllCourses(PageRequestDTO pageReq)
    {
        log.info("Fetching all courses with {}", pageReq);
        Pageable pageable = PaginationUtil.toPageable(pageReq, "createdAt"); // or "name"
        Page<Course> page = courseRepository.findAll(pageable);
        log.info("All Courses fetched with size: {}", page.getSize());
        return PaginationUtil.toPagedResponse(page, CourseMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public CourseResponseDTO getCourseByTitle(String title)
    {
        Course course = courseRepository.findByTitleIgnoreCase(title)
                .orElseThrow(() -> {
                    log.warn("Course not found with title: {}", title);
                    return new ResourceNotFoundException("Course not found with title: " + title);
                });
        log.info("Course fetched with title: {}", course.getTitle());
        return CourseMapper.toDTO(course);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponseDTO<CourseResponseDTO> searchByTitle(String title, PageRequestDTO pageReq)
    {
        log.info("Searching courses by title: {}", title);
        Pageable pageable = PaginationUtil.toPageable(pageReq, "createdAt");
        Page<Course> page = courseRepository.findByTitleContainingIgnoreCase(title, pageable);
        log.info("Fetched all Courses with given title: {}", page.getContent().size());
        return PaginationUtil.toPagedResponse(page, CourseMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponseDTO<CourseResponseDTO> findByDuration(BigDecimal duration, PageRequestDTO pageReq)
    {
        log.info("Finding courses by duration: {} hours with pagination {}", duration, pageReq);
        Pageable pageable = PaginationUtil.toPageable(pageReq, "createdAt"); // or "title"
        Page<Course> page = courseRepository.findByDuration(duration, pageable);
        return PaginationUtil.toPagedResponse(page, CourseMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponseDTO<CourseResponseDTO> findByFeeRange(BigDecimal min, BigDecimal max, PageRequestDTO pageReq)
    {
        log.info("Finding courses with fee between {} and {} with pagination {}", min, max, pageReq);
        Pageable pageable = PaginationUtil.toPageable(pageReq, "createdAt"); // or "fee"
        Page<Course> page = courseRepository.findByFeeBetween(min, max, pageable);
        log.info("Fetched all Courses with given Fee range: {}", page.getContent().size());
        return PaginationUtil.toPagedResponse(page, CourseMapper::toDTO);
    }

    private void checkOwnershipOrAdmin(Course course)
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName(); // logged-in username
        String role = authentication.getAuthorities().iterator().next().getAuthority(); // e.g., ROLE_INSTRUCTOR, ROLE_ADMIN
        if (role.equals("ROLE_ADMIN")) {
            return;
        }
        Instructor instructor = course.getInstructor();
        if (instructor == null || !instructor.getInstructorId().equals(username)) {
            log.warn("User {} not allowed to modify course {}", username, course.getCourseId());
            throw new AccessDeniedException("You are not allowed to modify this course");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponseDTO<CourseResponseDTO> getCoursesByInstructorId(String instructorId, PageRequestDTO pageReq)
    {
        log.info("Finding courses for instructor {} with pagination {}", instructorId, pageReq);
        Pageable pageable = PaginationUtil.toPageable(pageReq, "createdAt"); // default sort
        Page<Course> page = courseRepository.findByInstructor_InstructorId(instructorId, pageable);
        log.info("Fetched all Courses with given instructorId: {}", page.getContent().size());
        return PaginationUtil.toPagedResponse(page, CourseMapper::toDTO);
    }

    @Override
    public CourseResponseDTO updateCourse(String courseId, CourseRequestDTO requestDTO)
    {
        log.info("Updating course with ID: {}", courseId);
        Course existingCourse = courseRepository.findByCourseId(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with ID: " + courseId));
        checkOwnershipOrAdmin(existingCourse);
        courseRepository.findByTitleIgnoreCase(requestDTO.getTitle()).ifPresent(existing -> {
            if (!existing.getCourseId().equals(courseId)) {
                throw new ResourceAlreadyExistsException("Another course exists with the same title");
            }
        });
        existingCourse.setTitle(requestDTO.getTitle());
        if (requestDTO.getDescription() != null) {
            existingCourse.setDescription(requestDTO.getDescription());
        }
        existingCourse.setDuration(requestDTO.getDuration());
        existingCourse.setFee(requestDTO.getFee());
        if (requestDTO.getInstructorId() != null && !requestDTO.getInstructorId().isBlank() && !requestDTO.getInstructorId().equals(existingCourse.getInstructor().getInstructorId())) {
            if (!SecurityContextHolder.getContext().getAuthentication()
                    .getAuthorities().iterator().next().getAuthority().equals("ROLE_ADMIN")) {
                throw new AccessDeniedException("Only admin can reassign instructor");
            }
            Instructor instructor = instructorRepository.findByInstructorId(requestDTO.getInstructorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Instructor not found with ID: " + requestDTO.getInstructorId()));
            existingCourse.setInstructor(instructor);
        }
        Course updated = courseRepository.save(existingCourse);
        log.info("Course updated successfully with ID: {}", updated.getCourseId());
        return CourseMapper.toDTO(updated);
    }

    @Override
    public ResponseDTO deleteCourse(String courseId)
    {
        log.info("Deleting course with ID: {}", courseId);
        Course course = courseRepository.findByCourseId(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with ID: " + courseId));

        if (course.getCourseStatus() == CourseStatus.DELETED) {
            log.warn("Course Already Deleted");
            throw new InvalidUserStateException("Cannot delete course, already Deleted.");
        }
        checkOwnershipOrAdmin(course);
        course.setCourseStatus(CourseStatus.DELETED);
        Course savedCourse = courseRepository.save(course);
        log.info("Course deleted successfully with ID: {}", savedCourse.getCourseId());
        return ResponseDTO.builder()
                .statusCode(HttpStatus.OK.toString())
                .statusMessage("Course deleted successfully with courseId: " + savedCourse.getCourseId())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponseDTO<StudentResponseDTO> getStudentsByCourseId(String courseId, PageRequestDTO pageReq)
    {
        courseRepository.findByCourseId(courseId)
                .orElseThrow(() -> {
                    log.warn("Invalid courseId, course not found!");
                    return new ResourceNotFoundException("Course not found with id: " + courseId);
                });
        Pageable pageable = PaginationUtil.toPageable(pageReq, "createdAt"); // default sort by createdAt
        Page<Enrollment> enrollments = enrollmentRepository.findByCourse_CourseId(courseId, pageable);
        log.info("Found {} enrollments for course {}", enrollments.getTotalElements(), courseId);
        return PaginationUtil.toPagedResponse(enrollments, e -> StudentMapper.toDTO(e.getStudent()));
    }

    @Override
    public InstructorResponseDTO getInstructorByCourseId(String courseId)
    {
        Course course = courseRepository.findByCourseId(courseId).orElseThrow(() -> {
            log.warn("Invalid courseId");
            return new ResourceNotFoundException("Invalid courseId");
        });
        return InstructorMapper.toDTO(course.getInstructor());
    }

    /**
     * Validates status transitions to ensure business rules are enforced.
     *
     * @param currentStatus current {@link AuthUserStatus} of the user
     * @param newStatus     desired {@link AuthUserStatus} to update to
     * @throws InvalidUserStateException if transition is not allowed
     */
    private void validateStatusTransition(CourseStatus currentStatus, CourseStatus newStatus)
    {
        if (newStatus == CourseStatus.CREATED) {
            throw new InvalidUserStateException("Invalid status. Cannot be created");
        }
        if (currentStatus == newStatus) {
            throw new InvalidUserStateException("User already has the given status.");
        }
        if (currentStatus == CourseStatus.DELETED) {
            throw new InvalidUserStateException("Cannot reactivate a deleted user. Use restore endpoints instead.");
        }
        if (newStatus == CourseStatus.DELETED) {
            throw new InvalidUserStateException("Use soft delete endpoints instead of direct status update for deletion.");
        }
        if (currentStatus == CourseStatus.COMPLETED && newStatus == CourseStatus.IN_PROGRESS) {
            throw new InvalidUserStateException("Expired accounts require special reactivation process.");
        }
    }

}
