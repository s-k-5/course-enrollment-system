package com.sandeep.courseenrollment.exception;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.extern.slf4j.Slf4j;

/**
 * Exception thrown when user authentication fails due to invalid credentials.
 * <p>
 * This is typically thrown when username/password do not match.
 * It is handled at the global exception handler level and translated into
 * a structured API error response.
 * </p>
 */
@Schema(description = "Exception thrown when authentication fails due to invalid credentials")
@Slf4j
public class InvalidCredentialsException extends RuntimeException
{


    /**
     * Constructs a new InvalidCredentialsException with the specified detail message.
     * Logs the warning immediately for security monitoring purposes.
     *
     * @param message the detail message providing context on the invalid credentials error
     * @throws IllegalArgumentException if the message is null or empty
     */
    public InvalidCredentialsException(String message)
    {
        super(validateMessage(message));

        // Log immediately for traceability and security monitoring
        log.warn("Invalid credentials attempt detected: {}", message);
    }

    /**
     * Validates that the exception message is not null or empty.
     *
     * @param message the message to validate
     * @return the validated message
     * @throws IllegalArgumentException if the message is null or empty
     */
    private static String validateMessage(String message)
    {
        if (message == null || message.trim().isEmpty()) {
            log.error("InvalidCredentialsException created with empty message");
            throw new IllegalArgumentException("Exception message cannot be null or empty");
        }
        return message;
    }

}