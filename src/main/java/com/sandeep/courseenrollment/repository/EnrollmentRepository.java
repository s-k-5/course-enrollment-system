package com.sandeep.courseenrollment.repository;

import com.sandeep.courseenrollment.entity.Enrollment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Enrollment entity.
 * Provides CRUD operations and custom finder methods.
 */
@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long>
{

    /**
     * Find enrollment by unique enrollmentId.
     *
     * @param enrollmentId unique enrollment identifier
     * @return Optional<Enrollment>
     */
    Optional<Enrollment> findByEnrollmentId(String enrollmentId);

    /**
     * Get all enrollments for a given student.
     *
     * @param studentId student's unique ID
     * @return list of enrollments
     */
    Page<Enrollment> findByStudent_StudentId(String studentId, Pageable pageable);

    /**
     * Get all enrollments for a given course.
     *
     * @param courseId course's unique ID
     * @return list of enrollments
     */
    Page<Enrollment> findByCourse_CourseId(String courseId, Pageable pageable);

    /**
     * Check if an enrollment exists for a student and a course.
     *
     * @param studentId student's unique ID
     * @param courseId  course's unique ID
     * @return true if exists, false otherwise
     */
    boolean existsByStudent_StudentIdAndCourse_CourseId(String studentId, String courseId);

}
