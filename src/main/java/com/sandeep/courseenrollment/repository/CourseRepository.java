package com.sandeep.courseenrollment.repository;

import com.sandeep.courseenrollment.entity.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Repository interface for Course entity.
 * Provides CRUD operations and custom finder methods for courses.
 *
 * <p>
 * Extends JpaRepository to inherit standard CRUD operations and paging/sorting support.
 * </p>
 */
@Repository
public interface CourseRepository extends JpaRepository<Course, Long>
{

    /**
     * Finds a course by its unique courseId.
     *
     * @param courseId unique course ID
     * @return Optional containing the course if found
     */
    Optional<Course> findByCourseId(String courseId);

    /**
     * Checks if a course exists with the given courseId.
     *
     * @param courseId unique course ID
     * @return true if a course with the given ID exists, false otherwise
     */
    boolean existsByCourseId(String courseId);

    /**
     * Retrieves a list of courses whose title contains the given keyword (case-insensitive).
     *
     * @param title partial or full title
     * @return list of matching courses
     */
    Page<Course> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    /**
     * Retrieves courses having the exact duration with pagination support.
     *
     * @param duration course duration
     * @param pageable pagination information
     * @return a page of matching courses
     */
    Page<Course> findByDuration(BigDecimal duration, Pageable pageable);

    /**
     * Retrieves courses with fee in the given range with pagination support.
     *
     * @param min      minimum fee
     * @param max      maximum fee
     * @param pageable pagination information
     * @return a page of matching courses
     */
    Page<Course> findByFeeBetween(BigDecimal min, BigDecimal max, Pageable pageable);

    /**
     * Find a course by its exact title (case-insensitive).
     * Useful for uniqueness validation and retrieval.
     *
     * @param title exact course title
     * @return Optional containing the course if found
     */
    Optional<Course> findByTitleIgnoreCase(String title);

    /**
     * Checks if a course exists with the given courseId and belongs to the specified instructor.
     *
     * @param courseId     course ID
     * @param instructorId instructor ID
     * @return true if the course exists and is assigned to the instructor, false otherwise
     */
    boolean existsByCourseIdAndInstructor_InstructorId(String courseId, String instructorId);

    /**
     * Retrieves a paginated list of courses assigned to a specific instructor.
     *
     * @param instructorId instructor ID
     * @param pageable     pagination information
     * @return a page of courses for the instructor
     */
    Page<Course> findByInstructor_InstructorId(String instructorId, Pageable pageable);
}
