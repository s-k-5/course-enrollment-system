package com.sandeep.courseenrollment.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.sandeep.courseenrollment.enums.CourseStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Represents a Course offered in the system.
 * Stores information like course title, description, duration, and fee.
 */
@Entity
@Table(name = "courses", uniqueConstraints = @UniqueConstraint(columnNames = "courseId"))
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Course extends BaseEntity
{

    /**
     * Primary key of the course.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false)
    private Long id;

    /**
     * Unique CourseId Auto Generated (string/UUID-style or 10-digit).
     */
    @Column(name = "courseId", nullable = false, unique = true, length = 10)
    private String courseId;

    /**
     * Title of the course.
     */
    @Column(name = "title", unique = true, nullable = false)
    private String title;

    /**
     * Description of the course content.
     */
    @Column(name = "description")
    private String description;

    /**
     * Duration of the course in hours.
     */
    @Column(name = "duration", nullable = false)
    private BigDecimal duration;

    /**
     * Course fee.
     */
    @Column(name = "fee")
    private BigDecimal fee;

    /**
     * Status of the course (STARTED, IN_PROGRESS, COMPLETED, HIDDEN, DELETED).
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private CourseStatus courseStatus = CourseStatus.CREATED;


    /**
     * List of enrollments associated with this course.
     * Each enrollment represents a student registered in the course.
     */
    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Enrollment> enrollments;

    /**
     * Instructor assigned to this course.
     * Represents the many-to-one relationship between courses and instructors —
     * a single instructor can teach multiple courses, but each course is linked to one instructor.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instructor_id", nullable = false)
    private Instructor instructor;

}

