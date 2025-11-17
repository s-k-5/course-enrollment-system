package com.sandeep.courseenrollment.entity;

import com.sandeep.courseenrollment.enums.RoleName;
import jakarta.persistence.*;
import lombok.*;

/**
 * Represents a Role entity in the system.
 * Used to define user roles for access control (e.g., ADMIN, INSTRUCTOR, STUDENT).
 * Each user can be associated with one or more roles for authorization purposes.
 */
@Entity
@Table(name = "auth_roles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role
{

    /**
     * Primary key of the role entity.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false)
    private Long id;

    /**
     * Name of the role, defined as an Enum.
     * Examples: ROLE_ADMIN, ROLE_INSTRUCTOR, ROLE_STUDENT.
     * Must be unique across the system.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "role_name", nullable = false, unique = true, updatable = false)
    private RoleName roleName;

}
