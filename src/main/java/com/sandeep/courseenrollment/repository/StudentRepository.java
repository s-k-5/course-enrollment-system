package com.sandeep.courseenrollment.repository;

import com.sandeep.courseenrollment.entity.Student;
import com.sandeep.courseenrollment.enums.StudentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Student entity.
 * Provides CRUD operations and custom finders for student management.
 *
 * <p><b>Production Considerations:</b></p>
 * <ul>
 *   <li>All string parameters should be validated for null and empty values at service layer</li>
 *   <li>Soft delete operations should be transactional and include proper auditing</li>
 *   <li>Pagination should be used for large datasets to prevent memory issues</li>
 * </ul>
 */
@Repository
public interface StudentRepository extends JpaRepository<Student, Long>
{

    /**
     * Find student by studentId (10-digit unique identifier).
     *
     * @param studentId unique 10-digit student ID (not null or empty, exactly 10 digits)
     * @return Optional containing Student if found
     * @throws IllegalArgumentException if studentId is null, empty, or invalid format
     */
    Optional<Student> findByStudentId(String studentId);

    /**
     * Find student by studentId with specific status.
     *
     * @param studentId unique 10-digit student ID (not null or empty)
     * @param status    the student status to filter by (not null)
     * @return Optional containing Student if found with matching status
     * @throws IllegalArgumentException if studentId is null/empty or status is null
     */
    Optional<Student> findByStudentIdAndStatus(String studentId, StudentStatus status);

    /**
     * Find all students with specific status with pagination support.
     *
     * @param status   the status to filter by (not null)
     * @param pageable pagination information (not null)
     * @return Page of students matching the status
     * @throws IllegalArgumentException if status or pageable is null
     */
    Page<Student> findAllByStatus(StudentStatus status, Pageable pageable);

    /**
     * Find all active students (non-deleted status).
     *
     * @param pageable pagination information (not null)
     * @return Page of students matching the status
     * @throws IllegalArgumentException if status or pageable is null
     */
    @Query("SELECT s FROM Student s WHERE s.status != 'DELETED'")
    Page<Student> findAllActiveStudents(Pageable pageable);

    /**
     * Soft delete a student by marking status as DELETED.
     * This operation should be executed within a transactional context.
     *
     * @param studentId the student ID to soft delete (not null or empty)
     * @return number of affected rows
     * @throws IllegalArgumentException if studentId is null or empty
     */
    @Modifying
    @Query("UPDATE Student s SET s.status = 'DELETED' WHERE s.studentId = :studentId")
    int softDeleteByStudentId(@Param("studentId") String studentId);

    /**
     * Check if a student exists with given studentId and specific status.
     *
     * @param studentId the student ID to check (not null or empty)
     * @param status    the status to check (not null)
     * @return true if exists with given status, false otherwise
     * @throws IllegalArgumentException if studentId is null/empty or status is null
     */
    boolean existsByStudentIdAndStatus(String studentId, StudentStatus status);

    /**
     * Checks if a student with the given mobile number already exists.
     * Mobile number should be validated for format at service layer.
     *
     * @param mobile student's mobile number (not null or empty, valid format)
     * @return true if exists, false otherwise
     * @throws IllegalArgumentException if mobile is null or empty
     */
    boolean existsByMobile(String mobile);

    /**
     * Checks if a student with the given email already exists.
     * Email should be validated for format at service layer.
     *
     * @param email student's email address (not null or empty, valid format)
     * @return true if exists, false otherwise
     * @throws IllegalArgumentException if email is null or empty
     */
    boolean existsByEmail(String email);

    /**
     * Find student by mobile number.
     *
     * @param mobile student's mobile number (not null or empty)
     * @return Optional containing Student if found
     * @throws IllegalArgumentException if mobile is null or empty
     */
    Optional<Student> findByMobile(String mobile);

    /**
     * Find student by email address.
     *
     * @param email student's email address (not null or empty)
     * @return Optional containing Student if found
     * @throws IllegalArgumentException if email is null or empty
     */
    Optional<Student> findByEmail(String email);

    /**
     * Find student by mobile number with specific status.
     *
     * @param mobile student's mobile number (not null or empty)
     * @param status the status to filter by (not null)
     * @return Optional containing Student if found with matching status
     * @throws IllegalArgumentException if mobile is null/empty or status is null
     */
    Optional<Student> findByMobileAndStatus(String mobile, StudentStatus status);

    /**
     * Find student by email address with specific status.
     *
     * @param email  student's email address (not null or empty)
     * @param status the status to filter by (not null)
     * @return Optional containing Student if found with matching status
     * @throws IllegalArgumentException if email is null/empty or status is null
     */
    Optional<Student> findByEmailAndStatus(String email, StudentStatus status);

    /**
     * Checks if a student exists with the given studentId (any status).
     *
     * @param studentId unique student ID (not null or empty)
     * @return true if exists, false otherwise
     * @throws IllegalArgumentException if studentId is null or empty
     */
    boolean existsByStudentId(String studentId);

}
