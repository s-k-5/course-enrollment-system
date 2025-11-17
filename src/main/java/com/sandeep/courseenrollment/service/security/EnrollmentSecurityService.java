package com.sandeep.courseenrollment.service.security;

import com.sandeep.courseenrollment.entity.Enrollment;
import com.sandeep.courseenrollment.exception.ResourceNotFoundException;
import com.sandeep.courseenrollment.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Security service to handle enrollment-level access control.
 * Provides methods to check ownership and roles of the authenticated user.
 */
@Service("enrollmentSecurityService")
@RequiredArgsConstructor
@Slf4j
public class EnrollmentSecurityService
{

    private final EnrollmentRepository enrollmentRepository;

    /**
     * Checks if the authenticated user is the owner of the given enrollment.
     *
     * @param enrollmentId   the enrollment ID
     * @param authentication the authentication object of the current user
     * @return true if the user owns the enrollment
     * @throws ResourceNotFoundException if enrollment does not exist
     */
    public boolean isEnrollOwner(String enrollmentId, Authentication authentication)
    {
        String username = authentication.getName();
        Optional<Enrollment> enrollment = enrollmentRepository.findByEnrollmentId(enrollmentId);

        if (enrollment.isPresent()) {
            boolean isOwner = username.equals(enrollment.get().getStudent().getStudentId());
            log.info("Enrollment ownership check for user {} on enrollment {}: {}", username, enrollmentId, isOwner);
            return isOwner;
        } else {
            log.warn("Enrollment not found for enrollmentId {}", enrollmentId);
            throw new ResourceNotFoundException("Enrollment not found, Invalid enrollmentId");
        }
    }

    public boolean hasAdminRole(Authentication authentication)
    {
        boolean hasRole = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_ADMIN"));
        log.debug("Admin role check for {}: {}", authentication.getName(), hasRole);
        return hasRole;
    }

    public boolean hasInstructorRole(Authentication authentication)
    {
        boolean hasRole = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_INSTRUCTOR"));
        log.debug("Instructor role check for {}: {}", authentication.getName(), hasRole);
        return hasRole;
    }

    public boolean hasStudentRole(Authentication authentication)
    {
        boolean hasRole = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_STUDENT"));
        log.debug("Student role check for {}: {}", authentication.getName(), hasRole);
        return hasRole;
    }

    /**
     * Returns the primary role of the authenticated user.
     *
     * @param authentication current authentication context
     * @return role name (ADMIN, INSTRUCTOR, STUDENT, or UNKNOWN)
     */
    public String getUserRole(Authentication authentication)
    {
        String role = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("ROLE_UNKNOWN")
                .replace("ROLE_", "");
        log.debug("Primary role for {}: {}", authentication.getName(), role);
        return role;
    }

}
