package com.sandeep.courseenrollment.entity;

import com.sandeep.courseenrollment.enums.EnrollmentStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "enrollments", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"student_id", "course_id"})
})
public class Enrollment extends BaseEntity
{

    /**
     * Primary key of the enrollment.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Unique Enrollment Id, auto-generated (10-digit).
     */
    @Column(name = "enrollmentId", nullable = false, unique = true, length = 10)
    private String enrollmentId;


    /**
     * The student associated with this enrollment.
     * Many-to-one relationship: a student can have multiple enrollments.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    /**
     * The course associated with this enrollment.
     * Many-to-one relationship: a course can have multiple enrollments.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    /**
     * Date when the student enrolled in the course.
     * Automatically set at creation.
     */
    @CreationTimestamp
    @Column(name = "enrollment_date", nullable = false, updatable = false)
    private LocalDate enrollmentDate;

    /**
     * Date when the student withdrew from the course.
     * Nullable; set when enrollment is completed or withdrawn.
     */
    @Column(name = "dropped_date")
    private LocalDate droppedDate;

    /**
     * Status of the enrollment.
     * Default value is ENROLLED. Can be DROPPED or COMPLETED.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EnrollmentStatus status = EnrollmentStatus.ENROLLED;

    /**
     * Ensure default values are set before persisting.
     */
    @PrePersist
    private void onCreate()
    {
        if (this.enrollmentDate == null) {
            this.enrollmentDate = LocalDate.now();
        }
        if (this.status == null) {
            this.status = EnrollmentStatus.ENROLLED;
        }
    }
}
