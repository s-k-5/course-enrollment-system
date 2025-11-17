package com.sandeep.courseenrollment.service.impl;

import com.sandeep.courseenrollment.dto.common.PageRequestDTO;
import com.sandeep.courseenrollment.dto.common.PagedResponseDTO;
import com.sandeep.courseenrollment.dto.course.CourseResponseDTO;
import com.sandeep.courseenrollment.dto.general.ResponseDTO;
import com.sandeep.courseenrollment.entity.Course;
import com.sandeep.courseenrollment.entity.Instructor;
import com.sandeep.courseenrollment.exception.ResourceNotFoundException;
import com.sandeep.courseenrollment.repository.CourseRepository;
import com.sandeep.courseenrollment.repository.EnrollmentRepository;
import com.sandeep.courseenrollment.repository.InstructorRepository;
import com.sandeep.courseenrollment.util.PaginationUtil;
import com.sandeep.courseenrollment.util.TestUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.*;

import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CourseServiceImplTest
{

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private InstructorRepository instructorRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @InjectMocks
    private CourseServiceImpl courseService;

    private Instructor instructor;
    private Course course;

    @BeforeEach
    void setUp()
    {
        MockitoAnnotations.openMocks(this);

        instructor = Instructor.builder()
                .id(1L)
                .instructorId("INST123456")
                .name("John Doe")
                .email("john@example.com")
                .specialization("Computer Science")
                .build();

        course = TestUtil.buildCourse(instructor);
    }

//    @Test
//    void testCreateCourse_Success() {
//        CourseRequestDTO request = CourseRequestDTO.builder()
//                .title("Java Backend Development")
//                .description("Covers Java, Spring Boot")
//                .duration(BigDecimal.valueOf(120))
//                .fee(BigDecimal.valueOf(14999.50))
//                .instructorId("INST123456")
//                .build();
//
//        when(courseRepository.findByTitleIgnoreCase("Java Backend Development")).thenReturn(Optional.empty());
//        when(instructorRepository.findByInstructorId("INST123456")).thenReturn(Optional.of(instructor));
//        when(courseRepository.save(any(Course.class))).thenReturn(course);
//
//        CourseResponseDTO response = courseService.createCourse(request);
//
//        assertThat(response).isNotNull();
//        assertThat(response.getTitle()).isEqualTo("Java Backend Development");
//        assertThat(response.getInstructorName()).isEqualTo("John Doe");
//
//        verify(courseRepository, times(1)).save(any(Course.class));
//    }

//    @Test
//    void testCreateCourse_AlreadyExists() {
//        CourseRequestDTO request = CourseRequestDTO.builder()
//                .title("Java Backend Development")
//                .instructorId("INST123456")
//                .duration(BigDecimal.TEN)
//                .fee(BigDecimal.ONE)
//                .build();
//
//        when(courseRepository.findByTitleIgnoreCase("Java Backend Development"))
//                .thenReturn(Optional.of(course));
//
//        assertThatThrownBy(() -> courseService.createCourse(request))
//                .isInstanceOf(ResourceAlreadyExistsException.class);
//    }

    @Test
    void testGetCourseByCourseId_Success()
    {
        when(courseRepository.findByCourseId("COUR1234")).thenReturn(Optional.of(course));

        CourseResponseDTO response = courseService.getCourseByCourseId("COUR1234");

        assertThat(response).isNotNull();
        assertThat(response.getCourseId()).isEqualTo("COUR1234");
    }

    @Test
    void testGetCourseByCourseId_NotFound()
    {
        when(courseRepository.findByCourseId("COUR9999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> courseService.getCourseByCourseId("COUR9999"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void testGetAllCourses()
    {
        Page<Course> page = new PageImpl<>(Collections.singletonList(course));
        Pageable pageable = PaginationUtil.toPageable(new PageRequestDTO(0, 10), "createdAt");

        when(courseRepository.findAll(pageable)).thenReturn(page);

        PagedResponseDTO<CourseResponseDTO> response =
                courseService.getAllCourses(new PageRequestDTO(0, 10));

        assertThat(response.getContent()).hasSize(1);
        assertThat(response.getContent().get(0).getTitle()).isEqualTo("Java Backend Development");
    }

    @Test
    void testDeleteCourse_Success()
    {
        when(courseRepository.findByCourseId("COUR1234")).thenReturn(Optional.of(course));
        doNothing().when(courseRepository).delete(course);

        ResponseDTO response = courseService.deleteCourse("COUR1234");

        assertThat(response.getStatusCode()).isEqualTo("200");
        verify(courseRepository, times(1)).delete(course);
    }
}
