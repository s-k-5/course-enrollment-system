package com.sandeep.courseenrollment.service.impl;

import com.sandeep.courseenrollment.dto.common.PageRequestDTO;
import com.sandeep.courseenrollment.dto.common.PagedResponseDTO;
import com.sandeep.courseenrollment.dto.course.CourseResponseDTO;
import com.sandeep.courseenrollment.dto.general.ResponseDTO;
import com.sandeep.courseenrollment.dto.enrollment.EnrollmentRequestDTO;
import com.sandeep.courseenrollment.dto.enrollment.EnrollmentResponseDTO;
import com.sandeep.courseenrollment.entity.Course;
import com.sandeep.courseenrollment.entity.Enrollment;
import com.sandeep.courseenrollment.entity.Student;
import com.sandeep.courseenrollment.enums.CourseStatus;
import com.sandeep.courseenrollment.enums.EnrollmentStatus;
import com.sandeep.courseenrollment.enums.StudentStatus;
import com.sandeep.courseenrollment.exception.ResourceAlreadyExistsException;
import com.sandeep.courseenrollment.exception.ResourceNotFoundException;
import com.sandeep.courseenrollment.mapper.CourseMapper;
import com.sandeep.courseenrollment.mapper.EnrollmentMapper;
import com.sandeep.courseenrollment.mapper.StudentMapper;
import com.sandeep.courseenrollment.repository.CourseRepository;
import com.sandeep.courseenrollment.repository.EnrollmentRepository;
import com.sandeep.courseenrollment.repository.StudentRepository;
import com.sandeep.courseenrollment.service.EnrollmentService;
import com.sandeep.courseenrollment.service.security.EnrollmentSecurityService;
import com.sandeep.courseenrollment.util.PaginationUtil;
import com.sandeep.courseenrollment.util.UniqueIdGeneratorUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Implementation of {@link EnrollmentService}.
 * Handles all business logic related to course enrollments including:
 * - Student enrollment in courses
 * - Withdrawal from courses
 * - Retrieval of enrollments by enrollmentId, studentId, or courseId
 * - Fetching courses for a given student
 * - Validation of student and course existence
 * - Uniqueness checks to prevent duplicate enrollments
 * - Pagination support for listing enrollments
 *
 * <p>Uses {@link EnrollmentRepository}, {@link StudentRepository}, {@link CourseRepository}
 * for database operations, and {@link EnrollmentMapper}, {@link CourseMapper}, {@link StudentMapper}
 * for DTO conversions.</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class EnrollmentServiceImpl implements EnrollmentService
{

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentSecurityService enrollmentSecurityService;

    /**
     * {@inheritDoc}
     */
    @Override
    public EnrollmentResponseDTO enrollStudent(EnrollmentRequestDTO requestDTO, Authentication authentication)
    {
        log.info("Enrolling student {} to course {}", requestDTO.getStudentId(), requestDTO.getCourseId());
        if (enrollmentSecurityService.hasStudentRole(authentication) &&
                !requestDTO.getStudentId().equals(authentication.getName())) {
            log.warn("UnAuthorized Access: Invalid Student");
            throw new AccessDeniedException("Invalid Student provided");
        }
        Student student = studentRepository.findByStudentId(requestDTO.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + requestDTO.getStudentId()));
        if (student.getStatus() != StudentStatus.ACTIVE) {
            throw new IllegalStateException("Student is not ACTIVE, only ACTIVE student can be enrolled");
        }
        Course course = courseRepository.findByCourseId(requestDTO.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with ID: " + requestDTO.getCourseId()));

        if (course.getCourseStatus() == CourseStatus.COMPLETED || course.getCourseStatus() == CourseStatus.DELETED) {
            throw new IllegalStateException("Course is not CREATED/IN_PROGRESS state.");
        }
        if (enrollmentRepository.existsByStudent_StudentIdAndCourse_CourseId(requestDTO.getStudentId(), requestDTO.getCourseId())) {
            throw new ResourceAlreadyExistsException("Student is already enrolled in this course.");
        }
        Enrollment enrollment = EnrollmentMapper.toEntity(student, course);
        enrollment.setEnrollmentDate(LocalDate.now());
        enrollment.setEnrollmentId(UniqueIdGeneratorUtil.generateUniqueId());
        Enrollment saved = enrollmentRepository.save(enrollment);
        log.info("Enrollment successful for student {} in course {}", student.getStudentId(), course.getCourseId());
        return EnrollmentMapper.toDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public EnrollmentResponseDTO getByEnrollmentId(String enrollmentId)
    {
        Objects.requireNonNull(enrollmentId, "enrollmentId cannot be null");
        Enrollment enrollment = enrollmentRepository.findByEnrollmentId(enrollmentId)
                .orElseThrow(() -> {
                    log.error("Enrollment not found: {}", enrollmentId);
                    return new ResourceNotFoundException("Enrollment not found");
                });
        return EnrollmentMapper.toDTO(enrollment);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponseDTO<EnrollmentResponseDTO> getAllEnrollments(PageRequestDTO pageReq)
    {
        Pageable pageable = PaginationUtil.toPageable(pageReq, "createdAt"); // or "name"
        Page<Enrollment> page = enrollmentRepository.findAll(pageable);
        return PaginationUtil.toPagedResponse(page, EnrollmentMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponseDTO<EnrollmentResponseDTO> getByStudentId(String studentId, PageRequestDTO pageReq)
    {
        boolean studentExists = studentRepository.existsByStudentId(studentId);
        if (!studentExists) {
            log.error("Student not found: {}", studentId);
            throw new ResourceNotFoundException("Student not found with id: " + studentId);
        }
        Pageable pageable = PaginationUtil.toPageable(pageReq, "createdAt");    // or "name"
        Page<Enrollment> page = enrollmentRepository.findByStudent_StudentId(studentId, pageable);
        return PaginationUtil.toPagedResponse(page, EnrollmentMapper::toDTO);
    }


    @Override
    @Transactional(readOnly = true)
    public PagedResponseDTO<EnrollmentResponseDTO> getByCourseId(String courseId, PageRequestDTO pageReq)
    {
        boolean courseExists = courseRepository.existsByCourseId(courseId);
        if (!courseExists) {
            log.error("Course not found: {}", courseId);
            throw new ResourceNotFoundException("Course not found with id: " + courseId);
        }
        Pageable pageable = PaginationUtil.toPageable(pageReq, "createdAt"); // or "name"
        Page<Enrollment> page = enrollmentRepository.findByCourse_CourseId(courseId, pageable);
        return PaginationUtil.toPagedResponse(page, EnrollmentMapper::toDTO);
    }

    @Override
    public ResponseDTO withdrawEnrollment(String enrollmentId)
    {
        log.info("Withdrawing enrollment with ID: {}", enrollmentId);

        Enrollment enrollment = enrollmentRepository.findByEnrollmentId(enrollmentId)
                .orElseThrow(() -> {
                    log.error("Enrollment not found with ID: {}", enrollmentId);
                    return new ResourceNotFoundException("Enrollment not found");
                });

        if (EnrollmentStatus.DROPPED.equals(enrollment.getStatus())) {
            log.error("Enrollment {} already withdrawn", enrollmentId);
            throw new IllegalStateException("Enrollment already withdrawn");
        }
        enrollment.setStatus(EnrollmentStatus.DROPPED);
        enrollment.setDroppedDate(LocalDate.now());
        enrollmentRepository.save(enrollment);
        return ResponseDTO.builder()
                .statusCode("200")
                .statusMessage("Dropped from Enrollment Successfully")
                .build();
    }


    @Override
    @Transactional(readOnly = true)
    public boolean isInstructorOfCourse(String instructorId, String courseId)
    {
        Objects.requireNonNull(instructorId, "instructorId cannot be null");
        Objects.requireNonNull(courseId, "courseId cannot be null");
        return courseRepository.existsByCourseIdAndInstructor_InstructorId(courseId, instructorId);
    }


    @Override
    @Transactional(readOnly = true)
    public PagedResponseDTO<CourseResponseDTO> getCoursesByStudentId(String studentId, PageRequestDTO pageReq)
    {
        Objects.requireNonNull(studentId, "studentId cannot be null");
        Pageable pageable = PaginationUtil.toPageable(pageReq, "createdAt");
        Page<Enrollment> page = enrollmentRepository.findByStudent_StudentId(studentId, pageable);
        return PaginationUtil.toPagedResponse(page, enrollment -> CourseMapper.toDTO(enrollment.getCourse()));
    }

}
