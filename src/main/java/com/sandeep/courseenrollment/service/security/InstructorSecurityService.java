package com.sandeep.courseenrollment.service.security;

import com.sandeep.courseenrollment.repository.InstructorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

/**
 * Security service for instructor-level access control.
 * Provides methods to verify if an instructor is accessing their own resources.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class InstructorSecurityService
{

    private final InstructorRepository instructorRepository;

    /**
     * Checks if the authenticated instructor is accessing their own record by mobile.
     */
    public boolean isSelfByMobile(Authentication authentication, String mobile)
    {
        String username = authentication.getName();
        boolean isSelf = instructorRepository.findByMobile(mobile)
                .map(instructor -> instructor.getInstructorId().equals(username))
                .orElse(false);
        log.debug("Instructor self-check by mobile {}: {}", mobile, isSelf);
        return isSelf;
    }

    /**
     * Checks if the authenticated instructor is accessing their own record by email.
     */
    public boolean isSelfByEmail(Authentication authentication, String email)
    {
        String username = authentication.getName();
        boolean isSelf = instructorRepository.findByEmail(email)
                .map(instructor -> instructor.getInstructorId().equals(username))
                .orElse(false);
        log.debug("Instructor self-check by email {}: {}", email, isSelf);
        return isSelf;
    }

    /**
     * Checks if the authenticated instructor is accessing their own record by instructor ID.
     */
    public boolean isSelfByInstructorId(Authentication authentication, String instructorId)
    {
        String username = authentication.getName();
        boolean isSelf = username.equals(instructorId);
        log.debug("Instructor self-check by instructorId {}: {}", instructorId, isSelf);
        return isSelf;
    }

}
