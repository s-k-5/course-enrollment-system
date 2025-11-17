package com.sandeep.courseenrollment.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.sandeep.courseenrollment.enums.AuthUserStatus;
import com.sandeep.courseenrollment.enums.InstructorStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Represents an Instructor entity in the system.
 * Stores personal details of instructors like name, mobile, email, and date of joining.
 */
@Entity
@Table(name = "instructors", uniqueConstraints = @UniqueConstraint(columnNames = "instructorId"))
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Instructor extends BaseEntity
{

    /**
     * Primary key of the instructor.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false)
    private Long id;

    /**
     * Unique Instructor Id Auto Generated (10-Digits)
     */
    @Column(name = "instructorId", nullable = false, unique = true, length = 10)
    private String instructorId; // 10-digit unique string

    /**
     * Full name of the instructor.
     */
    @Column(name = "name", nullable = false)
    private String name;

    /**
     * Mobile number (must be unique).
     */
    @Column(name = "mobile", nullable = false, unique = true)
    private String mobile;

    /**
     * Email address (must be unique).
     */
    @Column(name = "email", unique = true)
    private String email;

    /**
     * Specialization of the instructor (e.g., Java, DBMS, Web Dev).
     */
    @Column(name = "specialization", nullable = false)
    private String specialization;

    /**
     * Date of joining.
     */
    @Column(name = "joining_date", nullable = false)
    private LocalDate joiningDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private InstructorStatus status = InstructorStatus.ACTIVE;

    /**
     * List of courses assigned to this instructor.
     * One instructor can teach multiple courses (one-to-many relationship).
     */
    @OneToMany(mappedBy = "instructor", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Course> courses;

    /**
     * User account linked to this instructor.
     * One-to-one relationship with User entity to handle authentication and roles.
     */
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false, unique = true)
    private AuthUser authUser;  // <-- link back to the auth-user


    /**
     * Soft delete the instructor by setting status to DELETED
     */
    public void softDelete()
    {
        this.status = InstructorStatus.DELETED;
        if (this.authUser != null) {
            this.authUser.setAuthUserStatus(AuthUserStatus.DELETED);
        }
    }

    /**
     * Check if instructor is deleted
     */
    public boolean isDeleted()
    {
        return this.status == InstructorStatus.DELETED;
    }

    /**
     * Check if instructor is active
     */
    public boolean isActive()
    {
        return this.status == InstructorStatus.ACTIVE;
    }

}