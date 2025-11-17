package com.sandeep.courseenrollment.service.security;

import com.sandeep.courseenrollment.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

/**
 * Security service for student-level access control.
 * Provides methods to verify if a student is accessing their own resources.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class StudentSecurityService
{

    private final StudentRepository studentRepository;

    /**
     * Checks if the authenticated student is accessing their own record by mobile.
     */
    public boolean isSelfByMobile(Authentication authentication, String mobile)
    {
        String username = authentication.getName();
        boolean isSelf = studentRepository.findByMobile(mobile)
                .map(student -> student.getStudentId().equals(username))
                .orElse(false);
        log.debug("Student self-check by mobile {}: {}", mobile, isSelf);
        return isSelf;
    }

    /**
     * Checks if the authenticated student is accessing their own record by email.
     */
    public boolean isSelfByEmail(Authentication authentication, String email)
    {
        String username = authentication.getName();
        boolean isSelf = studentRepository.findByEmail(email)
                .map(student -> student.getStudentId().equals(username))
                .orElse(false);
        log.debug("Student self-check by email {}: {}", email, isSelf);
        return isSelf;
    }

    /**
     * Checks if the authenticated student is accessing their own record by student ID.
     */
    public boolean isSelfByStudentId(Authentication authentication, String studentId)
    {
        String username = authentication.getName();
        boolean isSelf = username.equals(studentId);
        log.debug("Student self-check by studentId {}: {}", studentId, isSelf);
        return isSelf;
    }

}
