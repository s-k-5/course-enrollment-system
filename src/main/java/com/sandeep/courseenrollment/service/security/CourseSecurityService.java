package com.sandeep.courseenrollment.service.security;

import com.sandeep.courseenrollment.entity.Course;
import com.sandeep.courseenrollment.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

/**
 * Security service for validating access to Course resources.
 * <p>
 * Used in Spring Security SpEL expressions inside controllers
 * to ensure that only the course owner (instructor) or ADMIN can
 * access/modify course data.
 * </p>
 *
 * <p>Rules:</p>
 * <ul>
 *   <li>Student usernames are their {@code studentId}</li>
 *   <li>Instructor usernames are their {@code instructorId}</li>
 *   <li>Admin can access everything via role check</li>
 * </ul>
 * <p>
 * Example usage in controller:
 * <pre>
 *   @PreAuthorize("hasRole('ADMIN') or @courseSecurityService.isCourseOwner(#courseId, authentication)")
 * </pre>
 *
 */
@Service("courseSecurityService")
@RequiredArgsConstructor
@Slf4j
public class CourseSecurityService
{

    private final CourseRepository courseRepository;

    /**
     * Validate that the authenticated instructor is the owner of the given course.
     *
     * @param courseId       the course ID being accessed
     * @param authentication the current authenticated principal
     * @return true if the authenticated instructor owns the course, false otherwise
     */
    public boolean isCourseOwner(String courseId, Authentication authentication)
    {
        String username = authentication.getName();
        log.debug("Validating course ownership. courseId={}, authUser={}", courseId, username);

        return courseRepository.findByCourseId(courseId)
                .map(Course::getInstructor)
                .map(instructor -> {
                    boolean match = instructor.getInstructorId().equals(username);
                    if (!match) {
                        log.warn("Access denied. User={} is not owner of courseId={}", username, courseId);
                    }
                    return match;
                })
                .orElse(false);
    }

    /**
     * Check if user has admin role.
     *
     * @param authentication current authentication context
     * @return true if user has ADMIN role, false otherwise
     */
    public boolean hasAdminRole(Authentication authentication)
    {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_ADMIN"));
    }

    /**
     * Check if user has instructor role.
     *
     * @param authentication current authentication context
     * @return true if user has INSTRUCTOR role, false otherwise
     */
    public boolean hasInstructorRole(Authentication authentication)
    {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_INSTRUCTOR"));
    }

    /**
     * Check if user has student role.
     *
     * @param authentication current authentication context
     * @return true if user has STUDENT role, false otherwise
     */
    public boolean hasStudentRole(Authentication authentication)
    {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_STUDENT"));
    }

    /**
     * Get the role of the authenticated user.
     *
     * @param authentication current authentication context
     * @return the primary role of the user (ADMIN, INSTRUCTOR, or STUDENT)
     */
    public String getUserRole(Authentication authentication)
    {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("ROLE_UNKNOWN")
                .replace("ROLE_", "");
    }

}
