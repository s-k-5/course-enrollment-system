package com.sandeep.courseenrollment;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;


/**
 * Entry point for the Course Enrollment System application.
 * <p>
 * This application provides APIs for managing students, instructors,
 * courses, and enrollments with role-based access control.
 * </p>
 * <p>
 * Features:
 * <ul>
 *   <li>Spring Boot 3.x microservice architecture</li>
 *   <li>Role-based access control with JWT security</li>
 *   <li>JPA with auditing enabled</li>
 *   <li>OpenAPI/Swagger integration for API documentation</li>
 * </ul>
 *
 * @author Sandeep
 * @since 2025
 */
@SpringBootApplication
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
@Slf4j
public class CourseEnrollmentApplication
{

    /**
     * Main method. Starts the Spring Boot application.
     *
     * @param args application arguments
     */
    public static void main(String[] args)
    {
        log.info("Starting Course Enrollment System application...");
        SpringApplication.run(CourseEnrollmentApplication.class, args);
        log.info("Course Enrollment System application started successfully.");
    }

}
