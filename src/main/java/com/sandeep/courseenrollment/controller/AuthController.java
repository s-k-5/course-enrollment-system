package com.sandeep.courseenrollment.controller;

import com.sandeep.courseenrollment.dto.auth.AuthUserRequestDTO;
import com.sandeep.courseenrollment.dto.auth.AuthUserResponseDTO;
import com.sandeep.courseenrollment.dto.auth.change_admin_username.ChangeAdminUserNameRequestDTO;
import com.sandeep.courseenrollment.dto.auth.change_password.ChangePasswordRequestDTO;
import com.sandeep.courseenrollment.dto.auth.user_login.LoginRequestDTO;
import com.sandeep.courseenrollment.dto.auth.user_login.LoginResponseDTO;
import com.sandeep.courseenrollment.dto.auth.user_status.UpdateAuthUserStatusRequestDTO;
import com.sandeep.courseenrollment.dto.common.PageRequestDTO;
import com.sandeep.courseenrollment.dto.common.PagedResponseDTO;
import com.sandeep.courseenrollment.dto.general.ErrorResponseDTO;
import com.sandeep.courseenrollment.dto.general.ResponseDTO;
import com.sandeep.courseenrollment.dto.instructor.InstructorRequestDTO;
import com.sandeep.courseenrollment.dto.instructor.InstructorResponseDTO;
import com.sandeep.courseenrollment.dto.student.StudentRequestDTO;
import com.sandeep.courseenrollment.dto.student.StudentResponseDTO;
import com.sandeep.courseenrollment.enums.AuthUserStatus;
import com.sandeep.courseenrollment.service.*;
import com.sandeep.courseenrollment.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * AuthController handles authentication and account management operations.
 * <p>
 * Endpoints:
 * - Login / Logout
 * - Change Password
 * - Admin Registration
 * - Change Admin Username
 * - Fetch Admins by status
 * <p>
 * Base Path: /api/auth
 * <p>
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "Endpoints for user authentication and account management")
public class AuthController
{

    private final AuthService authService;

    /**
     * Authenticates a user and generates a JWT token.
     *
     * @param requestDTO The login request containing username and password.
     * @return {@link LoginResponseDTO} containing JWT token and user details.
     */
    @Operation(summary = "Login and get JWT token")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login successful",
                    content = @Content(schema = @Schema(implementation = LoginResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Invalid credentials",
                    content = @Content(schema = @Schema(implementation = ResponseDTO.class)))
    })
    @PostMapping("/login")
    @PreAuthorize("permitAll()")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO requestDTO)
    {
        log.info("API CALL: Login attempt for username [{}]", requestDTO.getUserName());
        LoginResponseDTO response = authService.login(requestDTO);
        log.info("API SUCCESS: User [{}] logged in successfully", response.getUserName());
        return ResponseEntity.ok(response);
    }

    /**
     * Create a new student in the system.
     * Allow everyone to register (no token needed)
     *
     * @param requestDTO the request body containing student details
     * @return {@link StudentResponseDTO} containing created student details
     */
    @Operation(summary = "Register a new student",
            description = "Registers a student with basic details. No authentication required.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Student created successfully",
                    content = @Content(schema = @Schema(implementation = StudentResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Validation failed or student already exists",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PostMapping("/student/register")
    @PreAuthorize("permitAll()")
    public ResponseEntity<StudentResponseDTO> registerStudent(@Valid @RequestBody StudentRequestDTO requestDTO)
    {
        log.info("API Call: Register student with request: {}", requestDTO);
        StudentResponseDTO createdStudent = authService.registerStudent(requestDTO);
        log.info("API Success: Student registered with studentId = {}", createdStudent.getStudentId());
        return ResponseEntity.ok(createdStudent);
    }

    /**
     * Register a new instructor.
     * <p>Public endpoint (no authentication required).</p>
     *
     * @param requestDTO Instructor request data.
     * @return The created instructor response DTO.
     * * @throws ResourceAlreadyExistsException if the instructor email or mobile already exists.
     */
    @Operation(summary = "Create a new instructor")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Instructor created successfully",
                    content = @Content(schema = @Schema(implementation = InstructorResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Validation failed or instructor already exists",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PostMapping("/instructor/register")
    @PreAuthorize("permitAll()")
    public ResponseEntity<InstructorResponseDTO> registerInstructor(@Valid @RequestBody InstructorRequestDTO requestDTO)
    {
        log.info("API Call: Register a new instructor = {}", requestDTO);
        InstructorResponseDTO created = authService.registerInstructor(requestDTO);
        log.info("API Success: Instructor registered with ID = {}", created.getInstructorId());
        return ResponseEntity.ok(created);
    }

    /**
     * Registers a new admin user. Can be performed only by Admin role.
     */
    @Operation(summary = "Register a new admin user", description = "Restricted to Admin role. Registers another admin.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Admin registered successfully",
                    content = @Content(schema = @Schema(implementation = AuthUserResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Validation error or username already exists",
                    content = @Content(schema = @Schema(implementation = ResponseDTO.class)))
    })
    @PostMapping("/admin/register")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AuthUserResponseDTO> registerAdmin(@Valid @RequestBody AuthUserRequestDTO requestDTO)
    {
        log.info("API CALL: Register new admin user [{}]", requestDTO.getUserName());
        AuthUserResponseDTO responseDTO = authService.registerAdminUser(requestDTO);
        log.info("API SUCCESS: Admin [{}] registered with role [{}]", responseDTO.getUserName(), responseDTO.getRoleName());
        return ResponseEntity.ok(responseDTO);
    }

    /**
     * Get all admin users (Admin only).
     */
    @Operation(summary = "Get all admin users", description = "Restricted to Admin role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Admins retrieved successfully",
                    content = @Content(schema = @Schema(implementation = AuthUserResponseDTO.class)))
    })
    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PagedResponseDTO<AuthUserResponseDTO>> getAllAdmins(@Valid @ModelAttribute PageRequestDTO pageReq)
    {
        log.info("API CALL: Fetching all admin users");
        PagedResponseDTO<AuthUserResponseDTO> admins = authService.getAllAdmins(pageReq);
        log.info("API SUCCESS: Retrieved [{}] admin users", admins.getPageSize());
        return ResponseEntity.ok(admins);
    }

    /**
     * Get all active admin users (Admin only).
     */
    @Operation(summary = "Get all active admin users", description = "Restricted to Admin role.")
    @GetMapping("/admin/active")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PagedResponseDTO<AuthUserResponseDTO>> getActiveAdmins(@Valid @ModelAttribute PageRequestDTO pageReq)
    {
        log.info("API CALL: Fetch active admin users");
        PagedResponseDTO<AuthUserResponseDTO> admins = authService.getAdminsByStatus(AuthUserStatus.ACTIVE, pageReq);
        log.info("API SUCCESS: Retrieved [{}] active admin users", admins.getPageSize());
        return ResponseEntity.ok(admins);
    }

    /**
     * Get all inactive admin users (Admin only).
     */
    @Operation(summary = "Get all deleted admin users")
    @GetMapping("/admin/deleted")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PagedResponseDTO<AuthUserResponseDTO>> getDeletedAdmins(@Valid @ModelAttribute PageRequestDTO pageReq)
    {
        log.info("API CALL: Fetch deleted admin users");
        PagedResponseDTO<AuthUserResponseDTO> admins = authService.getAdminsByStatus(AuthUserStatus.DELETED, pageReq);
        log.info("API SUCCESS: Retrieved [{}] deleted admin users", admins.getPageSize());
        return ResponseEntity.ok(admins);
    }

    /**
     * Allows an authenticated user to change their own password.
     * <p>
     * Only the owner of the account can change their password. Admin cannot change other users' passwords here.
     *
     * @param authentication Current authentication object from Spring Security context.
     * @return {@link ResponseDTO} indicating success or failure.
     */
    @Operation(summary = "Change password for logged-in user", description = "Only the account owner can change their password.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Password updated successfully",
                    content = @Content(schema = @Schema(implementation = ResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Old password incorrect",
                    content = @Content(schema = @Schema(implementation = ResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = ResponseDTO.class)))
    })
    @PutMapping("/change-password")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT') or hasRole('INSTRUCTOR')")
    public ResponseEntity<ResponseDTO> updateAuthUserPassword(
            @Valid @RequestBody ChangePasswordRequestDTO requestDTO,
            Authentication authentication)
    {
        log.info("API CALL: Change password request for auth user [{}]", requestDTO.getUserName());
        ResponseDTO responseDTO = authService.updateAuthUserPassword(requestDTO, authentication);
        log.info("API SUCCESS: Password updated for user [{}]", requestDTO.getUserName());
        return ResponseEntity.ok(responseDTO);
    }

    /**
     * Change username of an admin user. Only authenticated users can perform this.
     */
    @Operation(summary = "Change admin username", description = "Allows an authenticated admin to change their username")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Username updated successfully",
                    content = @Content(schema = @Schema(implementation = AuthUserResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(schema = @Schema(implementation = ResponseDTO.class)))
    })
    @PutMapping("/admin/change-username")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AuthUserResponseDTO> updateAdminUserName(
            @Valid @RequestBody ChangeAdminUserNameRequestDTO requestDTO,
            Authentication authentication)
    {
        log.info("API CALL: Change username request from [{}] to [{}]", requestDTO.getUserName(), requestDTO.getNewUserName());
        AuthUserResponseDTO responseDTO = authService.updateAdminUserName(requestDTO, authentication);
        log.info("API SUCCESS: Admin username updated to [{}]", responseDTO.getUserName());
        return ResponseEntity.ok(responseDTO);
    }

    /**
     * Update auth-user status (Admin/Student/Instructor) - Admin only
     */
    @Operation(summary = "Update user status", description = "Update status of any user (Admin/Student/Instructor). Admin only.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User status updated successfully",
                    content = @Content(schema = @Schema(implementation = ResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = ResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid status transition",
                    content = @Content(schema = @Schema(implementation = ResponseDTO.class)))
    })
    @PutMapping("/user/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResponseDTO> updateAuthUserStatus(
            @Valid @RequestBody UpdateAuthUserStatusRequestDTO requestDTO)
    {
        log.info("API CALL: Update status for user [{}] to [{}]", requestDTO.getUserName(), requestDTO.getStatus());
        ResponseDTO response = authService.updateAuthUserStatus(requestDTO);
        log.info("API SUCCESS: User [{}] status updated to [{}]", requestDTO.getUserName(), requestDTO.getStatus());
        return ResponseEntity.ok(response);
    }

    /**
     * Soft delete an auth user (Admin only).
     */
    @Operation(summary = "Soft delete auth user", description = "Soft delete a user (Admin/Student/Instructor). Admin only.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User soft deleted successfully",
                    content = @Content(schema = @Schema(implementation = ResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = ResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "User already deleted",
                    content = @Content(schema = @Schema(implementation = ResponseDTO.class)))
    })
    @DeleteMapping("/user/{userName}")
    @PreAuthorize("#userName == authentication.name or hasRole('ADMIN')")
    public ResponseEntity<ResponseDTO> softDeleteAuthUser(@PathVariable String userName)
    {
        log.info("API CALL: Soft delete request for user [{}]", userName);
        ResponseDTO response = authService.softDeleteAuthUser(userName);
        log.info("API SUCCESS: User [{}] soft deleted successfully", userName);
        return ResponseEntity.ok(response);
    }

    /**
     * Restore a soft deleted auth user (Admin only).
     */
    @Operation(summary = "Restore soft deleted auth user", description = "Restore a soft deleted user. Admin only.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User restored successfully",
                    content = @Content(schema = @Schema(implementation = ResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = ResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "User is not deleted",
                    content = @Content(schema = @Schema(implementation = ResponseDTO.class)))
    })
    @PostMapping("/user/restore/{userName}")
    @PreAuthorize("#userName == authentication.name or hasRole('ADMIN')")
    public ResponseEntity<ResponseDTO> restoreAuthUser(@PathVariable String userName)
    {
        log.info("API CALL: Restore request for user [{}]", userName);
        ResponseDTO response = authService.restoreAuthUser(userName);
        log.info("API SUCCESS: User [{}] restored successfully", userName);
        return ResponseEntity.ok(response);
    }

    /**
     * Permanently delete an auth user (Admin only).
     */
    @Operation(summary = "Permanent delete auth user", description = "Completely removes user from DB. Admin only.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User permanently deleted successfully",
                    content = @Content(schema = @Schema(implementation = ResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = ResponseDTO.class)))
    })
    @DeleteMapping("/user/permanent/{userName}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResponseDTO> permanentDeleteAuthUser(@PathVariable String userName)
    {
        log.info("API CALL: Permanent delete request for user [{}]", userName);
        ResponseDTO response = authService.permanentDeleteAuthUser(userName);
        log.info("API SUCCESS: User [{}] permanently deleted", userName);
        return ResponseEntity.ok(response);
    }

    /**
     * Logs out the currently authenticated user and invalidates the JWT token.
     *
     * @param authHeader Authorization header containing the Bearer token.
     * @return {@link ResponseDTO} indicating successful logout.
     */
    @Operation(summary = "Logout user and invalidate JWT token", description = "Requires valid authentication.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Logout successful",
                    content = @Content(schema = @Schema(implementation = ResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Token invalid or expired",
                    content = @Content(schema = @Schema(implementation = ResponseDTO.class)))
    })
    @PostMapping("/logout")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ResponseDTO> logout(@RequestHeader("Authorization") String authHeader)
    {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("API ERROR: Missing or invalid Authorization header");
            return ResponseEntity.badRequest()
                    .body(ResponseDTO.builder()
                            .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.toString())
                            .statusMessage("Invalid or missing Authorization header")
                            .build());
        }
        String token = authHeader.replace("Bearer ", "");
        log.info("API CALL: Logout request (token masked)");
        ResponseDTO responseDTO = authService.logout(token);
        log.info("API SUCCESS: Logout completed");
        return ResponseEntity.ok(responseDTO);
    }

}
