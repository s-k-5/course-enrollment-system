package com.sandeep.courseenrollment.enums;

import io.swagger.v3.oas.annotations.Hidden;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

@Getter
@Slf4j
@Hidden
public enum InstructorStatus
{
    /**
     * Instructor is active and allowed to log in.
     */
    ACTIVE("Active and allowed to login"),

    /**
     * Instructor is temporarily suspended by admin.
     * Cannot log in until reactivated.
     */
    SUSPENDED("Temporarily suspended by admin"),

    /**
     * Instructor is soft-deleted. Login is permanently blocked
     * unless admin restores the account.
     */
    DELETED("Soft deleted, not allowed to login"),

    /**
     * Instructor account expired due to system rules (e.g. subscription end).
     * Requires admin override to reactivate.
     */
    EXPIRED("Account expired, not allowed to login");

    private final String description;

    InstructorStatus(String description)
    {
        this.description = description;
    }

}