package com.sandeep.courseenrollment.mapper;

import com.sandeep.courseenrollment.dto.enrollment.EnrollmentResponseDTO;
import com.sandeep.courseenrollment.entity.Course;
import com.sandeep.courseenrollment.entity.Enrollment;
import com.sandeep.courseenrollment.entity.Student;
import com.sandeep.courseenrollment.enums.EnrollmentStatus;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

/**
 * Utility class for mapping between {@link Enrollment} entity and related DTOs.
 * Provides static methods for converting between entity and data transfer objects.
 * Contains static mapping methods to ensure clean separation of layers.
 * This class cannot be instantiated.
 */
@Slf4j
@Hidden
public class EnrollmentMapper
{

    /**
     * Private constructor to prevent instantiation of this utility class.
     *
     * @throws UnsupportedOperationException if instantiation is attempted
     */
    private EnrollmentMapper()
    {
        throw new UnsupportedOperationException("Utility class - cannot be instantiated");
    }

    /**
     * Converts {@link Enrollment} entity to {@link EnrollmentResponseDTO}.
     * Validates input parameters and logs the mapping process.
     *
     * @param enrollment Enrollment entity to convert, must not be null
     * @return EnrollmentResponseDTO containing enrollment details
     * @throws NullPointerException if enrollment, student, or course is null
     */
    public static EnrollmentResponseDTO toDTO(Enrollment enrollment)
    {
        Objects.requireNonNull(enrollment, "Enrollment entity must not be null");
        Objects.requireNonNull(enrollment.getStudent(), "Enrollment student must not be null");
        Objects.requireNonNull(enrollment.getCourse(), "Enrollment course must not be null");

        log.debug("Mapping Enrollment entity to EnrollmentResponseDTO for enrollmentId: {}", enrollment.getEnrollmentId());

        try {
            return EnrollmentResponseDTO.builder()
                    .enrollmentId(enrollment.getEnrollmentId())
                    .student(StudentMapper.toDTO(enrollment.getStudent()))
                    .course(CourseMapper.toDTO(enrollment.getCourse()))
                    .status(enrollment.getStatus())
                    .enrollmentDate(enrollment.getEnrollmentDate())
                    .droppedDate(enrollment.getDroppedDate())
                    .createdAt(enrollment.getCreatedAt())
                    .updatedAt(enrollment.getUpdatedAt())
                    .build();
        } catch (Exception e) {
            log.error("Failed to map Enrollment to DTO for enrollmentId: {}", enrollment.getEnrollmentId(), e);
            throw new IllegalArgumentException("Failed to create EnrollmentResponseDTO", e);
        }
    }

    /**
     * Converts student and course entities to {@link Enrollment} entity.
     * Sets default enrollment status and date.
     *
     * @param student Student entity to enroll, must not be null
     * @param course  Course entity to enroll in, must not be null
     * @return Enrollment entity with mapped properties
     * @throws NullPointerException if either student or course is null
     */
    public static Enrollment toEntity(Student student, Course course)
    {
        Objects.requireNonNull(student, "Student must not be null");
        Objects.requireNonNull(course, "Course must not be null");

        log.debug("Mapping EnrollmentRequestDTO to Enrollment entity for studentId={} and courseId={}",
                student.getStudentId(), course.getCourseId());

        try {
            return Enrollment.builder()
                    .student(student)
                    .course(course)
                    .status(EnrollmentStatus.ENROLLED)
                    .build();
        } catch (Exception e) {
            log.error("Failed to create Enrollment entity for studentId={}, courseId={}",
                    student.getStudentId(), course.getCourseId(), e);
            throw new IllegalArgumentException("Failed to create Enrollment entity", e);
        }
    }

}
