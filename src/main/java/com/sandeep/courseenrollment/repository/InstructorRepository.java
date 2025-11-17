package com.sandeep.courseenrollment.repository;

import com.sandeep.courseenrollment.entity.Instructor;
import com.sandeep.courseenrollment.enums.InstructorStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Instructor entity.
 * Provides CRUD operations and custom finders for instructor management.
 *
 * <p><b>Production Considerations:</b></p>
 * <ul>
 *   <li>Input validation should be performed at service layer before repository calls</li>
 *   <li>Soft delete operations should be transactional and include proper auditing</li>
 *   <li>Use pagination for large result sets to optimize performance</li>
 * </ul>
 *
 */
@Repository
public interface InstructorRepository extends JpaRepository<Instructor, Long>
{

    /**
     * Find instructor by instructorId (10-digit unique identifier).
     *
     * @param instructorId unique 10-digit instructor ID (not null or empty, exactly 10 digits)
     * @return Optional containing Instructor if found
     * @throws IllegalArgumentException if instructorId is null, empty, or invalid format
     */
    Optional<Instructor> findByInstructorId(String instructorId);

    /**
     * Find instructor by instructorId with specific status.
     *
     * @param instructorId unique 10-digit instructor ID (not null or empty)
     * @param status       the instructor status to filter by (not null)
     * @return Optional containing Instructor if found with matching status
     * @throws IllegalArgumentException if instructorId is null/empty or status is null
     */
    Optional<Instructor> findByInstructorIdAndStatus(String instructorId, InstructorStatus status);


    /**
     * Checks if an instructor with the given mobile number already exists.
     * Mobile number should be validated for format at service layer.
     *
     * @param mobile instructor's mobile number (not null or empty, valid format)
     * @return true if exists, false otherwise
     * @throws IllegalArgumentException if mobile is null or empty
     */
    boolean existsByMobile(String mobile);


    /**
     * Checks if an instructor with the given email already exists.
     * Email should be validated for format at service layer.
     *
     * @param email instructor's email address (not null or empty, valid format)
     * @return true if exists, false otherwise
     * @throws IllegalArgumentException if email is null or empty
     */
    boolean existsByEmail(String email);


    /**
     * Find instructor by mobile number.
     *
     * @param mobile instructor's mobile number (not null or empty)
     * @return Optional containing Instructor if found
     * @throws IllegalArgumentException if mobile is null or empty
     */
    Optional<Instructor> findByMobile(String mobile);

    /**
     * Find instructor by mobile number with specific status.
     *
     * @param mobile instructor's mobile number (not null or empty)
     * @param status the status to filter by (not null)
     * @return Optional containing Instructor if found with matching status
     * @throws IllegalArgumentException if mobile is null/empty or status is null
     */
    Optional<Instructor> findByMobileAndStatus(String mobile, InstructorStatus status);

    /**
     * Find instructor by email address.
     *
     * @param email instructor's email address (not null or empty)
     * @return Optional containing Instructor if found
     * @throws IllegalArgumentException if email is null or empty
     */
    Optional<Instructor> findByEmail(String email);

    /**
     * Find instructor by email address with specific status.
     *
     * @param email  instructor's email address (not null or empty)
     * @param status the status to filter by (not null)
     * @return Optional containing Instructor if found with matching status
     * @throws IllegalArgumentException if email is null/empty or status is null
     */
    Optional<Instructor> findByEmailAndStatus(String email, InstructorStatus status);

    /**
     * Find all instructors with specific status with pagination support.
     *
     * @param status   the status to filter by (not null)
     * @param pageable pagination information (not null)
     * @return Page of instructors matching the status
     * @throws IllegalArgumentException if status or pageable is null
     */
    Page<Instructor> findAllByStatus(InstructorStatus status, Pageable pageable);

    /**
     * Find all active instructors (non-deleted status).
     *
     * @param pageable pagination information (not null)
     * @return Page of instructors matching the status
     * @throws IllegalArgumentException if status or pageable is null
     *
     */
    @Query("SELECT i FROM Instructor i WHERE i.status != 'DELETED'")
    Page<Instructor> findAllActiveInstructors(Pageable pageable);

    /**
     * Soft delete an instructor by marking status as DELETED.
     * This operation should be executed within a transactional context.
     *
     * @param instructorId the instructor ID to soft delete (not null or empty)
     * @return number of affected rows
     * @throws IllegalArgumentException if instructorId is null or empty
     */
    @Modifying
    @Query("UPDATE Instructor i SET i.status = 'DELETED' WHERE i.instructorId = :instructorId")
    int softDeleteByInstructorId(@Param("instructorId") String instructorId);

    /**
     * Check if an instructor exists with given instructorId and specific status.
     *
     * @param instructorId the instructor ID to check (not null or empty)
     * @param status       the status to check (not null)
     * @return true if exists with given status, false otherwise
     * @throws IllegalArgumentException if instructorId is null/empty or status is null
     */
    boolean existsByInstructorIdAndStatus(String instructorId, InstructorStatus status);

}
