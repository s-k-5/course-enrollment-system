package com.sandeep.courseenrollment.exception;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.extern.slf4j.Slf4j;

/**
 * Custom exception thrown when a requested resource (e.g., student, course) is not found in the system.
 * This exception is typically thrown when attempting to retrieve, update, or delete a resource
 * that does not exist in the database.
 */
@Schema(description = "Exception thrown when a requested resource is not found in the system")
@Slf4j
public class ResourceNotFoundException extends RuntimeException
{

    /**
     * Constructs a new ResourceNotFoundException with the specified detail message.
     * Logs the exception at ERROR level for production monitoring.
     *
     * @param message the detail message that provides information about the missing resource
     */
    public ResourceNotFoundException(String message)
    {
        super(message);
        log.error("Resource not found: {}", message);
    }

    /**
     * Constructs a new ResourceNotFoundException with the specified detail message and cause.
     * Logs the exception at ERROR level for production monitoring.
     *
     * @param message the detail message that provides information about the missing resource
     * @param cause   the root cause of the exception
     */
    public ResourceNotFoundException(String message, Throwable cause)
    {
        super(message, cause);
        log.error("Resource not found: {}, Cause: {}", message, cause.getMessage());
    }

}