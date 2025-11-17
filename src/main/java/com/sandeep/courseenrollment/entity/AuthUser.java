package com.sandeep.courseenrollment.entity;

import com.sandeep.courseenrollment.enums.AuthUserStatus;
import jakarta.persistence.*;
import lombok.*;

/**
 * Represents a User entity for authentication and authorization purposes.
 * Each User corresponds to either a Student or an Instructor in the system.
 * Stores login credentials and role information.
 */
@Entity
@Table(name = "auth_users", uniqueConstraints = @UniqueConstraint(columnNames = "userName"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthUser extends BaseEntity
{

    /**
     * Primary key of the user.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false)
    private Long id;

    /**
     * Username used for login.
     * For this application, it corresponds to the unique studentId or instructorId.
     */
    @Column(name = "user_name", nullable = false, unique = true)
    private String userName; // login name - studentId or instructorId

    /**
     * Password of the user.
     * Stored as a BCrypt hashed value for security.
     */
    @Column(name = "password", nullable = false)
    private String password; // BCrypt hashed

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private AuthUserStatus authUserStatus;

    /**
     * Role assigned to this user.
     * Represents the user's authority (e.g., ROLE_ADMIN, ROLE_INSTRUCTOR, ROLE_STUDENT).
     * Single role per user is enforced.
     */
    @ManyToOne(fetch = FetchType.EAGER)   // single role per user
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

}
