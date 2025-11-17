package com.sandeep.courseenrollment.exception;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.extern.slf4j.Slf4j;

/**
 * Exception thrown when an operation is attempted on a user in an invalid state.
 * <p>
 * Example: Trying to activate an already active user or deactivating a user
 * that is already inactive. It ensures business rules regarding user state
 * transitions are enforced.
 * </p>
 */
@Slf4j
@Schema(description = "Exception thrown when a user operation violates current state constraints")
public class InvalidUserStateException extends RuntimeException
{

    /**
     * Constructs a new InvalidUserStateException with the specified detail message.
     * Logs the error immediately for traceability and monitoring purposes.
     *
     * @param message the detail message providing context on the invalid user state
     * @throws IllegalArgumentException if the message is null or empty
     */
    public InvalidUserStateException(String message)
    {
        super(validateMessage(message));

        // Log immediately for traceability
        log.error("Invalid user state encountered: {}", message);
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
            log.error("InvalidUserStateException created with empty message");
            throw new IllegalArgumentException("Exception message cannot be null or empty");
        }
        return message;
    }

}