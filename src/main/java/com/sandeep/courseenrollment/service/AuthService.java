package com.sandeep.courseenrollment.service;

import com.sandeep.courseenrollment.dto.auth.AuthUserRequestDTO;
import com.sandeep.courseenrollment.dto.auth.AuthUserResponseDTO;
import com.sandeep.courseenrollment.dto.auth.change_admin_username.ChangeAdminUserNameRequestDTO;
import com.sandeep.courseenrollment.dto.auth.change_password.ChangePasswordRequestDTO;
import com.sandeep.courseenrollment.dto.auth.user_login.LoginRequestDTO;
import com.sandeep.courseenrollment.dto.auth.user_login.LoginResponseDTO;
import com.sandeep.courseenrollment.dto.auth.user_status.UpdateAuthUserStatusRequestDTO;
import com.sandeep.courseenrollment.dto.common.PageRequestDTO;
import com.sandeep.courseenrollment.dto.common.PagedResponseDTO;
import com.sandeep.courseenrollment.dto.general.ResponseDTO;
import com.sandeep.courseenrollment.dto.instructor.InstructorRequestDTO;
import com.sandeep.courseenrollment.dto.instructor.InstructorResponseDTO;
import com.sandeep.courseenrollment.dto.student.StudentRequestDTO;
import com.sandeep.courseenrollment.dto.student.StudentResponseDTO;
import com.sandeep.courseenrollment.enums.AuthUserStatus;
import org.springframework.security.core.Authentication;

/**
 * Service contract for authentication and user account management.
 *
 * <p>This interface defines operations for:
 * <ul>
 *     <li>User login and JWT token generation</li>
 *     <li>Student, instructor, and admin user registration</li>
 *     <li>Updating passwords, usernames, and user status</li>
 *     <li>Soft delete, restore, and permanent deletion of users</li>
 *     <li>User logout and token invalidation</li>
 * </ul>
 *
 * <p>Production-grade notes:
 * <ul>
 *     <li>Implementations must enforce proper validation and authorization</li>
 *     <li>All methods should log important events and errors using structured logging</li>
 *     <li>Exceptions should clearly communicate validation and security failures</li>
 *     <li>Input DTOs are assumed to be pre-validated using Bean Validation annotations</li>
 * </ul>
 */
public interface AuthService {

    /**
     * Authenticate a user and return login details including JWT token.
     *
     * @param requestDTO validated login request; must not be null
     * @return {@link LoginResponseDTO} containing token and user info
     * @throws IllegalArgumentException if {@code requestDTO} is null or contains invalid credentials
     */
    LoginResponseDTO login(LoginRequestDTO requestDTO);

    /**
     * Register a new student account.
     *
     * @param requestDTO validated student registration request; must not be null
     * @return {@link StudentResponseDTO} representing created student
     * @throws IllegalArgumentException if request is null or invalid
     */
    StudentResponseDTO registerStudent(StudentRequestDTO requestDTO);

    /**
     * Register a new instructor account.
     *
     * @param requestDTO validated instructor registration request; must not be null
     * @return {@link InstructorResponseDTO} representing created instructor
     * @throws IllegalArgumentException if request is null or invalid
     */
    InstructorResponseDTO registerInstructor(InstructorRequestDTO requestDTO);

    /**
     * Register a new admin user.
     *
     * @param requestDTO validated admin registration request; must not be null
     * @return created admin user details
     * @throws IllegalArgumentException when requestDTO is null or invalid
     */
    AuthUserResponseDTO registerAdminUser(AuthUserRequestDTO requestDTO);

    /**
     * Retrieve all admin users with pagination.
     *
     * @param pageReq pagination and sorting details; must not be null
     * @return {@link PagedResponseDTO} of {@link AuthUserResponseDTO}; empty list if none exist
     * @throws IllegalArgumentException if {@code pageReq} is null
     */
    PagedResponseDTO<AuthUserResponseDTO> getAllAdmins(PageRequestDTO pageReq);

    /**
     * Retrieve admin users filtered by status with pagination.
     *
     * @param authUserStatus status to filter; must not be null
     * @param pageReq        pagination and sorting details; must not be null
     * @return {@link PagedResponseDTO} of {@link AuthUserResponseDTO}; empty list if none match
     * @throws IllegalArgumentException if any parameter is null
     */
    PagedResponseDTO<AuthUserResponseDTO> getAdminsByStatus(AuthUserStatus authUserStatus, PageRequestDTO pageReq);

    /**
     * Change password for the currently authenticated user.
     *
     * @param requestDTO     validated change-password request; must not be null
     * @param authentication current authentication context; must not be null
     * @return {@link ResponseDTO} indicating success or failure
     * @throws IllegalArgumentException if inputs are null or invalid
     * @throws SecurityException        if caller is unauthorized
     */
    ResponseDTO updateAuthUserPassword(ChangePasswordRequestDTO requestDTO, Authentication authentication);

    /**
     * Change username for the currently authenticated admin user.
     *
     * @param requestDTO     validated change-username request; must not be null
     * @param authentication current authentication context; must not be null
     * @return {@link AuthUserResponseDTO} updated admin user details
     * @throws IllegalArgumentException if inputs are null or invalid
     * @throws SecurityException        if caller is unauthorized
     */
    AuthUserResponseDTO updateAdminUserName(ChangeAdminUserNameRequestDTO requestDTO, Authentication authentication);

    /**
     * Update the status (ACTIVE/INACTIVE) of an authenticated user.
     *
     * @param requestDTO validated status update request; must not be null
     * @return {@link ResponseDTO} indicating result
     * @throws IllegalArgumentException if request is null or invalid
     */
    ResponseDTO updateAuthUserStatus(UpdateAuthUserStatusRequestDTO requestDTO);

    /**
     * Soft delete an authenticated user (marks as deleted but retains record).
     *
     * @param userName username to soft delete; must not be null or blank
     * @return {@link ResponseDTO} indicating result
     * @throws IllegalArgumentException if username is null/blank
     */
    ResponseDTO softDeleteAuthUser(String userName);

    /**
     * Restore a previously soft-deleted user.
     *
     * @param userName username to restore; must not be null or blank
     * @return {@link ResponseDTO} indicating result
     * @throws IllegalArgumentException if username is null/blank
     */
    ResponseDTO restoreAuthUser(String userName);

    /**
     * Permanently delete a user (irreversible).
     *
     * @param userName username to delete; must not be null or blank
     * @return {@link ResponseDTO} indicating result
     * @throws IllegalArgumentException if username is null/blank
     */
    ResponseDTO permanentDeleteAuthUser(String userName);

    /**
     * Invalidate a JWT token to log a user out.
     *
     * @param token non-blank JWT token to invalidate; must not be null or empty
     * @return {@link ResponseDTO} indicating result of logout
     * @throws IllegalArgumentException if token is null or blank
     */
    ResponseDTO logout(String token);

}
