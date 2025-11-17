package com.sandeep.courseenrollment.service.impl;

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
import com.sandeep.courseenrollment.entity.AuthUser;
import com.sandeep.courseenrollment.entity.Instructor;
import com.sandeep.courseenrollment.entity.Role;
import com.sandeep.courseenrollment.entity.Student;
import com.sandeep.courseenrollment.enums.AuthUserStatus;
import com.sandeep.courseenrollment.enums.InstructorStatus;
import com.sandeep.courseenrollment.enums.RoleName;
import com.sandeep.courseenrollment.enums.StudentStatus;
import com.sandeep.courseenrollment.exception.InvalidUserStateException;
import com.sandeep.courseenrollment.exception.ResourceAlreadyExistsException;
import com.sandeep.courseenrollment.exception.ResourceNotFoundException;
import com.sandeep.courseenrollment.mapper.AuthUserMapper;
import com.sandeep.courseenrollment.mapper.InstructorMapper;
import com.sandeep.courseenrollment.mapper.StudentMapper;
import com.sandeep.courseenrollment.repository.InstructorRepository;
import com.sandeep.courseenrollment.repository.RoleRepository;
import com.sandeep.courseenrollment.repository.AuthUserRepository;
import com.sandeep.courseenrollment.repository.StudentRepository;
import com.sandeep.courseenrollment.security.AuthCustomUserDetails;
import com.sandeep.courseenrollment.security.JwtTokenStore;
import com.sandeep.courseenrollment.security.JwtUtil;
import com.sandeep.courseenrollment.service.AuthService;
import com.sandeep.courseenrollment.util.PaginationUtil;
import com.sandeep.courseenrollment.util.UniqueIdGeneratorUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Objects;


/**
 * Implementation of {@link AuthService} that handles authentication, authorization,
 * and account lifecycle operations including user registration, status management,
 * and credential updates.
 *
 * <p>Responsibilities:</p>
 * <ul>
 *     <li>Authenticate users and issue JWT tokens</li>
 *     <li>Register students, instructors, and admin users</li>
 *     <li>Update passwords and admin usernames securely</li>
 *     <li>Soft delete, restore, and permanently delete users with role-specific handling</li>
 *     <li>Maintain consistency between {@link AuthUser} and domain entities like {@link Student} and {@link Instructor}</li>
 * </ul>
 *
 * <p>Logging at DEBUG/INFO/WARN levels provides audit trails for sensitive operations.</p>
 * <p>Input validations enforce uniqueness, non-null fields, and correct status transitions.</p>
 * <p>Swagger annotations document API endpoints for production-grade OpenAPI specification.</p>
 * <p>Transactional boundaries ensure atomic updates of AuthUser and related entities.</p>
 */

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
@Tag(name = "Authentication Service", description = "Business logic for authentication and admin management")
public class AuthServiceImpl implements AuthService
{

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final AuthUserRepository authUserRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenStore jwtTokenStore;
    private final StudentRepository studentRepository;
    private final InstructorRepository instructorRepository;

    @Override
    @Operation(summary = "Authenticate user and return JWT")
    public LoginResponseDTO login(LoginRequestDTO loginRequestDTO)
    {
        log.debug("Login attempt for user [{}]", loginRequestDTO.getUserName());
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequestDTO.getUserName(),
                        loginRequestDTO.getPassword())
        );
        AuthCustomUserDetails principal = (AuthCustomUserDetails) auth.getPrincipal();
        if (principal.getStatus() == null || !principal.getStatus().equals(AuthUserStatus.ACTIVE)) {
            log.warn("Login blocked for inactive user [{}] with status [{}]",
                    principal.getUsername(), principal.getStatus());
            throw new ResourceNotFoundException("User account is not active. Please contact support.");
        }
        String role = principal.getAuthorities().stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .orElse("ROLE_STUDENT");
        String token = jwtUtil.generateToken(principal.getUsername(), role);
        jwtTokenStore.addToken(token); // store active token for logout validation
        log.info("User [{}] logged in successfully with role [{}]", principal.getUsername(), role);
        return new LoginResponseDTO(token, "Bearer", principal.getUsername());
    }

    @Override
    public StudentResponseDTO registerStudent(StudentRequestDTO requestDTO)
    {
        log.info("Creating student with request: {}", requestDTO);
        if (studentRepository.existsByMobile(requestDTO.getMobile())) {
            throw new ResourceAlreadyExistsException("Student with this mobile number already exists.");
        }
        if (requestDTO.getEmail() != null && studentRepository.existsByEmail(requestDTO.getEmail())) {
            throw new ResourceAlreadyExistsException("Student with this email already exists.");
        }
        String studentId = UniqueIdGeneratorUtil.generateUniqueId();
        Role studentRole = roleRepository.findByRoleName(RoleName.ROLE_STUDENT)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: ROLE_STUDENT"));

        AuthUser authUser = AuthUser.builder()
                .userName(studentId)
                .password(passwordEncoder.encode(requestDTO.getPassword()))
                .role(studentRole)
                .authUserStatus(AuthUserStatus.ACTIVE)
                .build();
        authUserRepository.save(authUser);

        Student student = Student.builder()
                .studentId(studentId)
                .name(requestDTO.getName())
                .email(requestDTO.getEmail())
                .mobile(requestDTO.getMobile())
                .dob(requestDTO.getDob())
                .authUser(authUser)
                .build();
        Student saved = studentRepository.save(student);

        return StudentMapper.toDTO(saved);
    }

    @Override
    public InstructorResponseDTO registerInstructor(InstructorRequestDTO requestDTO)
    {
        log.info("Creating instructor with mobile: {}", requestDTO.getMobile());
        if (instructorRepository.existsByMobile(requestDTO.getMobile())) {
            throw new ResourceAlreadyExistsException("Instructor with this mobile number already exists.");
        }
        if (requestDTO.getEmail() != null && instructorRepository.existsByEmail(requestDTO.getEmail())) {
            throw new ResourceAlreadyExistsException("Instructor with this email already exists.");
        }
        String instructorId = UniqueIdGeneratorUtil.generateUniqueId();
        Role instructorRole = roleRepository.findByRoleName(RoleName.ROLE_INSTRUCTOR)
                .orElseThrow(() -> new IllegalStateException("Role not found: ROLE_INSTRUCTOR"));

        AuthUser authUser = AuthUser.builder()
                .userName(instructorId)
                .password(passwordEncoder.encode(requestDTO.getPassword()))
                .role(instructorRole)
                .authUserStatus(AuthUserStatus.ACTIVE)
                .build();
        authUserRepository.save(authUser);

        Instructor instructor = Instructor.builder()
                .instructorId(instructorId)
                .name(requestDTO.getName())
                .mobile(requestDTO.getMobile())
                .email(requestDTO.getEmail())
                .specialization(requestDTO.getSpecialization())
                .joiningDate(LocalDate.now())
                .authUser(authUser)
                .build();
        Instructor savedInstructor = instructorRepository.save(instructor);
        return InstructorMapper.toDTO(savedInstructor);
    }

    @Override
    @Operation(summary = "Register a new admin user")
    public AuthUserResponseDTO registerAdminUser(AuthUserRequestDTO requestDTO)
    {
        log.info("Registering admin user [{}]", requestDTO.getUserName());
        if (authUserRepository.findByUserName(requestDTO.getUserName()).isPresent()) {
            log.warn("Registration failed - Username [{}] already exists", requestDTO.getUserName());
            throw new ResourceAlreadyExistsException("Username already exists");
        }
        Role role = roleRepository.findByRoleName(RoleName.ROLE_ADMIN)
                .orElseThrow(() -> {
                    log.error("ROLE_ADMIN Not Found!");
                    return new ResourceNotFoundException("ROLE_ADMIN Not Found!");
                });
        AuthUser newAuthUser = AuthUser.builder()
                .userName(requestDTO.getUserName())
                .password(passwordEncoder.encode(requestDTO.getPassword()))
                .authUserStatus(AuthUserStatus.ACTIVE)
                .role(role)
                .build();
        AuthUser savedAuthUser = authUserRepository.save(newAuthUser);
        log.info("Admin User registered successfully with userName: {}", savedAuthUser.getUserName());
        return AuthUserMapper.toDTO(savedAuthUser);
    }

    /**
     * Get all admin users.
     */
    @Override
    @Transactional(readOnly = true)
    @Operation(summary = "Get all admin users")
    public PagedResponseDTO<AuthUserResponseDTO> getAllAdmins(PageRequestDTO pageReq)
    {
        log.debug("Fetching all admin users");
        Role role = roleRepository.findByRoleName(RoleName.ROLE_ADMIN).orElseThrow(() -> new ResourceNotFoundException("Role not found"));
        Pageable pageable = PaginationUtil.toPageable(pageReq, "createdAt"); // or "name"
        Page<AuthUser> byRole = authUserRepository.findByRole(role, pageable);
        return PaginationUtil.toPagedResponse(byRole, AuthUserMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    @Operation(summary = "Get admins by status")
    public PagedResponseDTO<AuthUserResponseDTO> getAdminsByStatus(AuthUserStatus authUserStatus, PageRequestDTO pageReq)
    {
        log.debug("Fetching admin users with status {}", authUserStatus);
        Role role = roleRepository.findByRoleName(RoleName.ROLE_ADMIN).orElseThrow(() -> new ResourceNotFoundException("Role not found"));

        Pageable pageable = PaginationUtil.toPageable(pageReq, "createdAt"); // or "name"
        Page<AuthUser> byRole = authUserRepository.findByRoleAndAuthUserStatus(role, authUserStatus, pageable);
        return PaginationUtil.toPagedResponse(byRole, AuthUserMapper::toDTO);
    }

    /**
     * Change password for authenticated user.
     */
    @Override
    @Operation(summary = "Change authenticated user's password")
    public ResponseDTO updateAuthUserPassword(ChangePasswordRequestDTO requestDTO, Authentication authentication)
    {
        log.info("Password change request for user [{}]", requestDTO.getUserName());
        Objects.requireNonNull(authentication, "Authentication must not be null");
        if (!authentication.getName().equals(requestDTO.getUserName())) {
            log.warn("Unauthorized password change attempt by [{}]", authentication.getName());
            throw new AccessDeniedException("You cannot change another user's password");
        }
        if (Objects.equals(requestDTO.getOldPassword(), requestDTO.getNewPassword())) {
            log.warn("New password must be different from the current password");
            throw new IllegalArgumentException("New password must be different from the current password");
        }
        if (!authentication.getName().equals(requestDTO.getUserName())) {
            return ResponseDTO.builder()
                    .statusCode(HttpStatus.FORBIDDEN.toString())
                    .statusMessage("You can only change your own password")
                    .build();
        }
        AuthUser authUser = authUserRepository.findByUserName(requestDTO.getUserName())
                .orElseThrow(() -> {
                    log.warn("Password change failed - user [{}] not found", requestDTO.getUserName());
                    return new ResourceNotFoundException("User not found: " + requestDTO.getUserName());
                });
        if (!passwordEncoder.matches(requestDTO.getOldPassword(), authUser.getPassword())) {
            log.warn("Password change failed - invalid old password for user [{}]", requestDTO.getUserName());
            throw new ResourceNotFoundException("Old password is incorrect");
        }
        authUser.setPassword(passwordEncoder.encode(requestDTO.getNewPassword()));
        AuthUser savedAuthUser = authUserRepository.save(authUser);
        log.info("Password updated successfully for user: {}", savedAuthUser.getUserName());
        return ResponseDTO.builder()
                .statusCode(HttpStatus.OK.toString())
                .statusMessage("Password updated successfully for user: " + savedAuthUser.getUserName())
                .build();
    }

    @Override
    @Operation(summary = "Change admin's username")
    public AuthUserResponseDTO updateAdminUserName(ChangeAdminUserNameRequestDTO requestDTO, Authentication authentication)
    {
        Objects.requireNonNull(authentication, "Authentication must not be null");
        if (!authentication.getName().equals(requestDTO.getUserName())) {
            log.warn("Unauthorized username change attempt by [{}]", authentication.getName());
            throw new AccessDeniedException("You cannot change another user's username");
        }
        String currentUserName = requestDTO.getUserName();
        String newUserName = requestDTO.getNewUserName();
        Role adminRole = roleRepository.findByRoleName(RoleName.ROLE_ADMIN).orElseThrow(() -> {
            log.warn("ROLE_ADMIN Not Found");
            return new ResourceNotFoundException("ROLE_ADMIN Not Found");
        });
        AuthUser adminUser = authUserRepository.findByUserNameAndRole(currentUserName, adminRole).orElseThrow(() -> {
            log.warn("Admin user not found with given userName: {}", currentUserName);
            return new ResourceNotFoundException("Admin user not found with given userName: " + currentUserName);
        });
        if (!passwordEncoder.matches(requestDTO.getPassword(), adminUser.getPassword())) {
            log.warn("Invalid Password: [{}]", requestDTO.getUserName());
            throw new ResourceNotFoundException("Given password is incorrect");
        }
        if (authUserRepository.findByUserName(newUserName).isPresent()) {
            log.warn("Username already exists: {}", currentUserName);
            throw new ResourceAlreadyExistsException("Auth User already exists with given userName: " + newUserName);
        }
        adminUser.setUserName(newUserName);
        AuthUser savedAuthUser = authUserRepository.save(adminUser);
        log.info("Admin user userName updated successfully with new userName: {}", savedAuthUser.getUserName());

        return AuthUserMapper.toDTO(savedAuthUser);

    }

    @Override
    public ResponseDTO updateAuthUserStatus(UpdateAuthUserStatusRequestDTO requestDTO)
    {
        log.info("Updating status for user: {} to {}", requestDTO.getUserName(), requestDTO.getStatus());

        AuthUser authUser = authUserRepository.findByUserName(requestDTO.getUserName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + requestDTO.getUserName()));
        validateStatusTransition(authUser.getAuthUserStatus(), requestDTO.getStatus());
        authUser.setAuthUserStatus(requestDTO.getStatus());
        RoleName roleName = authUser.getRole().getRoleName();
        switch (roleName) {
            case ROLE_STUDENT -> {
                updateStudentStatus(authUser);
                authUserRepository.save(authUser); // Save authUser for students too
            }
            case ROLE_INSTRUCTOR -> {
                updateInstructorStatus(authUser);
                authUserRepository.save(authUser); // Save authUser for instructors too
            }
            default -> authUserRepository.save(authUser);
        }
        log.info("User {} status updated to {}", requestDTO.getUserName(), requestDTO.getStatus());
        return ResponseDTO.builder()
                .statusCode(HttpStatus.OK.name())
                .statusMessage("User status updated successfully")
                .build();
    }

    @Override
    @Operation(summary = "Soft delete auth user")
    public ResponseDTO softDeleteAuthUser(String userName)
    {
        log.info("Soft deleting user: {}", userName);

        AuthUser authUser = authUserRepository.findByUserName(userName)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + userName));

        // Check if user is already deleted
        if (authUser.getAuthUserStatus() == AuthUserStatus.DELETED) {
            log.warn("User {} is already deleted", userName);
            throw new InvalidUserStateException("User is already deleted");
        }

        // Set status to DELETED
        authUser.setAuthUserStatus(AuthUserStatus.DELETED);

        // Handle role-specific soft delete logic
        RoleName roleName = authUser.getRole().getRoleName();
        switch (roleName) {
            case ROLE_STUDENT -> softDeleteStudent(authUser);
            case ROLE_INSTRUCTOR -> softDeleteInstructor(authUser);
            case ROLE_ADMIN -> authUserRepository.save(authUser);
        }

        log.info("User {} soft deleted successfully", userName);
        return ResponseDTO.builder()
                .statusCode(HttpStatus.OK.name())
                .statusMessage("User soft deleted successfully")
                .build();
    }

    @Override
    @Operation(summary = "Restore soft deleted auth user")
    public ResponseDTO restoreAuthUser(String userName)
    {
        log.info("Restoring user: {}", userName);

        AuthUser authUser = authUserRepository.findByUserName(userName)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + userName));

        // Check if user is actually deleted
        if (authUser.getAuthUserStatus() != AuthUserStatus.DELETED) {
            log.warn("User {} is not deleted", userName);
            throw new InvalidUserStateException("User is not deleted");
        }

        // Set status to ACTIVE
        authUser.setAuthUserStatus(AuthUserStatus.ACTIVE);

        // Handle role-specific restore logic
        RoleName roleName = authUser.getRole().getRoleName();
        switch (roleName) {
            case ROLE_STUDENT -> restoreStudent(authUser);
            case ROLE_INSTRUCTOR -> restoreInstructor(authUser);
            case ROLE_ADMIN -> authUserRepository.save(authUser);
        }

        log.info("User {} restored successfully", userName);
        return ResponseDTO.builder()
                .statusCode(HttpStatus.OK.name())
                .statusMessage("User restored successfully")
                .build();
    }

    @Override
    public ResponseDTO permanentDeleteAuthUser(String userName)
    {
        log.warn("Attempting permanent delete for user: {}", userName);
        AuthUser authUser = authUserRepository.findByUserName(userName)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userName));

        // Handle role-specific permanent deletion
        RoleName roleName = authUser.getRole().getRoleName();
        switch (roleName) {
            case ROLE_STUDENT -> permanentDeleteStudent(authUser);
            case ROLE_INSTRUCTOR -> permanentDeleteInstructor(authUser);
            case ROLE_ADMIN -> log.info("Admin user deleted: {}", authUser.getUserName());
        }

        // Finally delete the auth user
        authUserRepository.delete(authUser);
        log.warn("User {} permanently deleted from system", userName);

        return ResponseDTO.builder()
                .statusCode(HttpStatus.OK.name())
                .statusMessage("User permanently deleted successfully")
                .build();

    }

    @Override
    @Operation(summary = "Logout user and invalidate token")
    public ResponseDTO logout(String token)
    {
        if (!jwtTokenStore.isTokenActive(token)) {
            log.warn("Logout failed - token already inactive or expired");
            throw new ResourceNotFoundException("Token is Already Invalid or Expired!");
        }
        jwtTokenStore.removeToken(token); // Remove token from in-memory store
        String username = jwtUtil.extractUsername(token);
        log.info("User [{}] logged out successfully, token invalidated", username);
        return ResponseDTO.builder()
                .statusCode(HttpStatus.OK.toString())
                .statusMessage("User logged out successfully with userName: " + username)
                .build();
    }

    /**
     * Validates status transitions to ensure business rules are enforced.
     *
     * @param currentStatus current {@link AuthUserStatus} of the user
     * @param newStatus     desired {@link AuthUserStatus} to update to
     * @throws InvalidUserStateException if transition is not allowed
     */
    private void validateStatusTransition(AuthUserStatus currentStatus, AuthUserStatus newStatus)
    {
        if (currentStatus == newStatus) {
            throw new InvalidUserStateException("User already has the given status.");
        }
        if (currentStatus == AuthUserStatus.DELETED) {
            throw new InvalidUserStateException("Cannot reactivate a deleted user. Use restore endpoints instead.");
        }
        if (newStatus == AuthUserStatus.DELETED) {
            throw new InvalidUserStateException("Use soft delete endpoints instead of direct status update for deletion.");
        }
        if (currentStatus == AuthUserStatus.EXPIRED && newStatus == AuthUserStatus.ACTIVE) {
            throw new InvalidUserStateException("Expired accounts require special reactivation process.");
        }
    }

    /**
     * Updates the {@link Student} status based on {@link AuthUserStatus}.
     *
     * @param authUser user whose student status should be updated
     */
    private void updateStudentStatus(AuthUser authUser)
    {
        Student student = studentRepository.findByStudentId(authUser.getUserName()).orElseThrow(() -> {
            log.warn("Student not found with given studentId: {}", authUser.getUserName());
            return new ResourceNotFoundException("Student not found with given studentId: " + authUser.getUserName());
        });
        student.setStatus(mapAuthUserStatusToStudentStatus(authUser.getAuthUserStatus()));
        studentRepository.save(student);
    }

    /**
     * Updates the {@link Instructor} status based on {@link AuthUserStatus}.
     *
     * @param authUser user whose instructor status should be updated
     */
    private void updateInstructorStatus(AuthUser authUser)
    {
        Instructor instructor = instructorRepository.findByInstructorId(authUser.getUserName()).orElseThrow(() -> {
            log.warn("Instructor not found with given instructorId: {}", authUser.getUserName());
            return new ResourceNotFoundException("Instructor not found with given instructorId: " + authUser.getUserName());
        });
        instructor.setStatus(mapAuthUserStatusToInstructorStatus(authUser.getAuthUserStatus()));
        instructorRepository.save(instructor);
    }

    /**
     * Maps {@link AuthUserStatus} to {@link StudentStatus}.
     *
     * @param authUserStatus the {@link AuthUserStatus} to map
     * @return corresponding {@link StudentStatus}
     */
    private StudentStatus mapAuthUserStatusToStudentStatus(AuthUserStatus authUserStatus)
    {
        return switch (authUserStatus) {
            case SUSPENDED -> StudentStatus.SUSPENDED; // Map suspended to inactive for students
            case DELETED -> StudentStatus.DELETED;
            case EXPIRED -> StudentStatus.EXPIRED; // Map expired to inactive for students
            default -> StudentStatus.ACTIVE;
        };
    }

    /**
     * Maps {@link AuthUserStatus} to {@link InstructorStatus}.
     *
     * @param authUserStatus the {@link AuthUserStatus} to map
     * @return corresponding {@link InstructorStatus}
     */
    private InstructorStatus mapAuthUserStatusToInstructorStatus(AuthUserStatus authUserStatus)
    {
        return switch (authUserStatus) {
            case SUSPENDED -> InstructorStatus.SUSPENDED;
            case DELETED -> InstructorStatus.DELETED;
            case EXPIRED -> InstructorStatus.EXPIRED;
            default -> InstructorStatus.ACTIVE;
        };
    }

    /**
     * Performs soft delete for a {@link Student} entity linked to the {@link AuthUser}.
     *
     * @param authUser the {@link AuthUser} to soft delete
     */
    private void softDeleteStudent(AuthUser authUser)
    {
        Student student = studentRepository.findByStudentId(authUser.getUserName())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with studentId: " + authUser.getUserName()));
        student.setStatus(StudentStatus.DELETED);
        studentRepository.save(student);
        authUserRepository.save(authUser); // Save authUser as well
    }

    /**
     * Performs soft delete for an {@link Instructor} entity linked to the {@link AuthUser}.
     *
     * @param authUser the {@link AuthUser} to soft delete
     */
    private void softDeleteInstructor(AuthUser authUser)
    {
        Instructor instructor = instructorRepository.findByInstructorId(authUser.getUserName())
                .orElseThrow(() -> new ResourceNotFoundException("Instructor not found with instructorId: " + authUser.getUserName()));
        instructor.setStatus(InstructorStatus.DELETED);
        instructorRepository.save(instructor);
        authUserRepository.save(authUser); // Save authUser as well
    }

    /**
     * Restores a previously soft-deleted {@link Student}.
     *
     * @param authUser the {@link AuthUser} whose student profile to restore
     */
    private void restoreStudent(AuthUser authUser)
    {
        Student student = studentRepository.findByStudentId(authUser.getUserName())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with studentId: " + authUser.getUserName()));
        student.setStatus(StudentStatus.ACTIVE);
        studentRepository.save(student);
        authUserRepository.save(authUser); // Save authUser as well
    }

    /**
     * Restores a previously soft-deleted {@link Instructor}.
     *
     * @param authUser the {@link AuthUser} whose instructor profile to restore
     */
    private void restoreInstructor(AuthUser authUser)
    {
        Instructor instructor = instructorRepository.findByInstructorId(authUser.getUserName())
                .orElseThrow(() -> new ResourceNotFoundException("Instructor not found with instructorId: " + authUser.getUserName()));
        instructor.setStatus(InstructorStatus.ACTIVE);
        instructorRepository.save(instructor);
        authUserRepository.save(authUser); // Save authUser as well
    }

    /**
     * Permanently deletes a {@link Student} entity linked to the {@link AuthUser}.
     *
     * @param authUser the {@link AuthUser} whose student profile to delete
     */
    private void permanentDeleteStudent(AuthUser authUser)
    {
        // Delete student profile first
        studentRepository.findByStudentId(authUser.getUserName())
                .ifPresent(studentRepository::delete);
        log.info("Student profile deleted for: {}", authUser.getUserName());
    }

    /**
     * Permanently deletes an {@link Instructor} entity linked to the {@link AuthUser}.
     *
     * @param authUser the {@link AuthUser} whose instructor profile to delete
     */
    private void permanentDeleteInstructor(AuthUser authUser)
    {
        // Delete instructor profile first
        instructorRepository.findByInstructorId(authUser.getUserName())
                .ifPresent(instructorRepository::delete);
        log.info("Instructor profile deleted for: {}", authUser.getUserName());
    }

}

