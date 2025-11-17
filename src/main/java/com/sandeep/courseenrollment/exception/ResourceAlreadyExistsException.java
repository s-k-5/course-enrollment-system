package com.sandeep.courseenrollment.exception;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.extern.slf4j.Slf4j;

/**
 * Custom exception thrown when trying to create or update a resource with duplicate values
 * that violate unique constraints (e.g., duplicate email, mobile number, or other unique fields).
 * This exception helps maintain data integrity by preventing duplicate entries in the system.
 */

@Schema(description = "Exception thrown when attempting to create or update a resource with duplicate values")
@Slf4j
public class ResourceAlreadyExistsException extends RuntimeException
{

    /**
     * Constructs a new ResourceAlreadyExistsException with the specified detail message.
     * Logs the exception at WARN level as this typically indicates a client-side validation issue.
     *
     * @param message the detail message that provides information about the duplicate resource
     */
    public ResourceAlreadyExistsException(String message)
    {
        super(message);
        log.warn("Resource already exists: {}", message);
    }

    /**
     * Constructs a new ResourceAlreadyExistsException with the specified detail message and cause.
     * Logs the exception at WARN level as this typically indicates a client-side validation issue.
     *
     * @param message the detail message that provides information about the duplicate resource
     * @param cause   the root cause of the exception
     */
    public ResourceAlreadyExistsException(String message, Throwable cause)
    {
        super(message, cause);
        log.warn("Resource already exists: {}, Cause: {}", message, cause.getMessage());
    }

}