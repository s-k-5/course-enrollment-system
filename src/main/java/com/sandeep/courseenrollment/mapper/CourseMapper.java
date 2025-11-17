package com.sandeep.courseenrollment.mapper;

import com.sandeep.courseenrollment.dto.course.CourseRequestDTO;
import com.sandeep.courseenrollment.dto.course.CourseResponseDTO;
import com.sandeep.courseenrollment.entity.Course;
import com.sandeep.courseenrollment.entity.Instructor;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

/**
 * Utility class for mapping between {@link Course} entity and related DTOs.
 * Provides static methods for converting between entity and data transfer objects.
 * Contains static mapping methods to ensure clean separation of layers.
 * This class cannot be instantiated.
 */
@Slf4j
@Hidden
public class CourseMapper
{

    /**
     * Private constructor to prevent instantiation of this utility class.
     *
     * @throws UnsupportedOperationException if instantiation is attempted
     */
    private CourseMapper()
    {
        throw new UnsupportedOperationException("Utility class - cannot be instantiated");
    }

    /**
     * Converts a {@link Course} entity to {@link CourseResponseDTO}.
     * Validates input parameters and logs the mapping process.
     *
     * @param course Course entity to convert, must not be null
     * @return CourseResponseDTO containing course details
     * @throws NullPointerException if the course or its instructor is null
     */
    public static CourseResponseDTO toDTO(Course course)
    {
        Objects.requireNonNull(course, "Course entity must not be null");
        Objects.requireNonNull(course.getInstructor(), "Course instructor must not be null");

        log.debug("Mapping Course entity to CourseResponseDTO for course id: {}", course.getCourseId());

        try {
            return CourseResponseDTO.builder()
                    .courseId(course.getCourseId())
                    .title(course.getTitle())
                    .description(course.getDescription())
                    .duration(course.getDuration())
                    .fee(course.getFee())
                    .instructorId(course.getInstructor().getInstructorId())
                    .instructorName(course.getInstructor().getName())
                    .courseStatus(course.getCourseStatus())
                    .createdAt(course.getCreatedAt())
                    .updatedAt(course.getUpdatedAt())
                    .build();
        } catch (Exception e) {
            log.error("Failed to map Course to DTO for courseId: {}", course.getCourseId(), e);
            throw new IllegalArgumentException("Failed to create CourseResponseDTO", e);
        }
    }

    /**
     * Converts a {@link CourseRequestDTO} to a {@link Course} entity.
     * Validates input parameters and logs the mapping process.
     *
     * @param dto        CourseRequestDTO to convert, must not be null
     * @param instructor Instructor entity to associate, must not be null
     * @return Course entity with mapped properties
     * @throws NullPointerException if either dto or instructor is null
     */
    public static Course toEntity(CourseRequestDTO dto, Instructor instructor)
    {
        Objects.requireNonNull(dto, "CourseRequestDTO must not be null");
        Objects.requireNonNull(instructor, "Instructor must not be null");


        log.debug("Mapping CourseRequestDTO to Course entity for title: {}", dto.getTitle());

        try {
            return Course.builder()
                    .title(dto.getTitle())
                    .description(dto.getDescription())
                    .duration(dto.getDuration())
                    .fee(dto.getFee())
                    .instructor(instructor)
                    .build();
        } catch (Exception e) {
            log.error("Failed to map CourseRequestDTO to entity for title: {}", dto.getTitle(), e);
            throw new IllegalArgumentException("Failed to create Course entity", e);
        }
    }

}
