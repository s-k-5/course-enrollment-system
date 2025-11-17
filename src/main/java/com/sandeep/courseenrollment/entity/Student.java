package com.sandeep.courseenrollment.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.sandeep.courseenrollment.enums.AuthUserStatus;
import com.sandeep.courseenrollment.enums.StudentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Represents a Student entity in the system.
 * Stores personal information of students like name, mobile, email, and date of birth.
 */
@Entity
@Table(name = "students", uniqueConstraints = @UniqueConstraint(columnNames = "studentId"))
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Student extends BaseEntity
{

    /**
     * Primary key of the student.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false)
    private Long id;

    /**
     * Unique Student Id Auto Generated (10-Digits)
     */
    @Column(name = "studentId", nullable = false, unique = true, length = 10)
    private String studentId; // 10-digit unique string

    /**
     * Full name of the student.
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
     * Date of birth.
     */
    @Column(name = "dob")
    private LocalDate dob;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private StudentStatus status = StudentStatus.ACTIVE;


    /**
     * List of enrollments associated with this student.
     * Each enrollment represents a course the student is registered in.
     */
    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Enrollment> enrollments;

    /**
     * Link to the User entity for authentication purposes.
     * Ensures each student has a unique user account.
     */
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false, unique = true)
    private AuthUser authUser;

    /**
     * Soft delete the student by setting status to DELETED
     */
    public void softDelete()
    {
        this.status = StudentStatus.DELETED;
        if (this.authUser != null) {
            this.authUser.setAuthUserStatus(AuthUserStatus.DELETED);
        }
    }

    /**
     * Check if student is deleted
     */
    public boolean isDeleted()
    {
        return this.status == StudentStatus.DELETED;
    }

}
