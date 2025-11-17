package com.sandeep.courseenrollment.service.impl;

import com.sandeep.courseenrollment.dto.common.PageRequestDTO;
import com.sandeep.courseenrollment.dto.enrollment.EnrollmentResponseDTO;
import com.sandeep.courseenrollment.entity.Course;
import com.sandeep.courseenrollment.entity.Enrollment;
import com.sandeep.courseenrollment.entity.Student;
import com.sandeep.courseenrollment.enums.EnrollmentStatus;
import com.sandeep.courseenrollment.exception.ResourceNotFoundException;
import com.sandeep.courseenrollment.repository.CourseRepository;
import com.sandeep.courseenrollment.repository.EnrollmentRepository;
import com.sandeep.courseenrollment.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class EnrollmentServiceImplTest
{

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private EnrollmentServiceImpl enrollmentService;

    private Student student;
    private Course course;
    private Enrollment enrollment;

    @BeforeEach
    void setUp()
    {
        MockitoAnnotations.openMocks(this);

        student = Student.builder()
                .id(1L)
                .studentId("STU1234567")
                .name("John Doe")
                .email("john@example.com")
                .mobile("9999999999")
                .build();

        course = Course.builder()
                .id(1L)
                .courseId("COURSE123")
                .title("Java Backend")
                .description("Spring Boot and JPA")
                .build();

        enrollment = Enrollment.builder()
                .id(1L)
                .enrollmentId("ENROLL123")
                .student(student)
                .course(course)
                .status(EnrollmentStatus.ENROLLED)
                .enrollmentDate(LocalDate.now())
                .build();
    }

//    @Test
//    void enrollStudent_success() {
//        EnrollmentRequestDTO request = new EnrollmentRequestDTO(student.getStudentId(), course.getCourseId());
//
//        when(studentRepository.findByStudentId(student.getStudentId())).thenReturn(Optional.of(student));
//        when(courseRepository.findByCourseId(course.getCourseId())).thenReturn(Optional.of(course));
//        when(enrollmentRepository.existsByStudent_StudentIdAndCourse_CourseId(student.getStudentId(), course.getCourseId()))
//                .thenReturn(false);
//        when(enrollmentRepository.save(any(Enrollment.class))).thenReturn(enrollment);
//
//        EnrollmentResponseDTO response = enrollmentService.enrollStudent(request);
//
//        assertThat(response.getEnrollmentId()).isEqualTo(enrollment.getEnrollmentId());
//        assertThat(response.getStatus()).isEqualTo(EnrollmentStatus.ENROLLED);
//
//        verify(enrollmentRepository, times(1)).save(any(Enrollment.class));
//    }
//
//    @Test
//    void enrollStudent_alreadyEnrolled() {
//        EnrollmentRequestDTO request = new EnrollmentRequestDTO(student.getStudentId(), course.getCourseId());
//
//        when(studentRepository.findByStudentId(student.getStudentId())).thenReturn(Optional.of(student));
//        when(courseRepository.findByCourseId(course.getCourseId())).thenReturn(Optional.of(course));
//        when(enrollmentRepository.existsByStudent_StudentIdAndCourse_CourseId(student.getStudentId(), course.getCourseId()))
//                .thenReturn(true);
//
//        assertThatThrownBy(() -> enrollmentService.enrollStudent(request))
//                .isInstanceOf(ResourceAlreadyExistsException.class);
//    }

    @Test
    void getByEnrollmentId_found()
    {
        when(enrollmentRepository.findByEnrollmentId("ENROLL123")).thenReturn(Optional.of(enrollment));

        EnrollmentResponseDTO response = enrollmentService.getByEnrollmentId("ENROLL123");

        assertThat(response.getEnrollmentId()).isEqualTo("ENROLL123");
    }

    @Test
    void getByEnrollmentId_notFound()
    {
        when(enrollmentRepository.findByEnrollmentId("INVALID")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> enrollmentService.getByEnrollmentId("INVALID"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getAllEnrollments_success()
    {
        Page<Enrollment> page = new PageImpl<>(List.of(enrollment));
        when(enrollmentRepository.findAll(any(Pageable.class))).thenReturn(page);

        var result = enrollmentService.getAllEnrollments(new PageRequestDTO(0, 10, "createdAt", "asc"));

        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    void getByStudentId_success()
    {
        when(studentRepository.existsByStudentId(student.getStudentId())).thenReturn(true);
        Page<Enrollment> page = new PageImpl<>(List.of(enrollment));
        when(enrollmentRepository.findByStudent_StudentId(eq(student.getStudentId()), any(Pageable.class)))
                .thenReturn(page);

        var result = enrollmentService.getByStudentId(student.getStudentId(), new PageRequestDTO(0, 10, "createdAt", "asc"));

        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    void getByStudentId_notFound()
    {
        when(studentRepository.existsByStudentId("INVALID")).thenReturn(false);

        assertThatThrownBy(() -> enrollmentService.getByStudentId("INVALID", new PageRequestDTO(0, 10, "createdAt", "asc")))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getByCourseId_success()
    {
        when(courseRepository.existsByCourseId(course.getCourseId())).thenReturn(true);
        Page<Enrollment> page = new PageImpl<>(List.of(enrollment));
        when(enrollmentRepository.findByCourse_CourseId(eq(course.getCourseId()), any(Pageable.class)))
                .thenReturn(page);

        var result = enrollmentService.getByCourseId(course.getCourseId(), new PageRequestDTO(0, 10, "createdAt", "asc"));

        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    void withdrawEnrollment_success()
    {
        when(enrollmentRepository.findByEnrollmentId("ENROLL123")).thenReturn(Optional.of(enrollment));
        when(enrollmentRepository.save(any(Enrollment.class))).thenReturn(enrollment);

        var response = enrollmentService.withdrawEnrollment("ENROLL123");

        assertThat(response.getStatusMessage()).contains("Dropped");
    }

    @Test
    void withdrawEnrollment_alreadyDropped()
    {
        enrollment.setStatus(EnrollmentStatus.DROPPED);
        when(enrollmentRepository.findByEnrollmentId("ENROLL123")).thenReturn(Optional.of(enrollment));

        assertThatThrownBy(() -> enrollmentService.withdrawEnrollment("ENROLL123"))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void isInstructorOfCourse_success()
    {
        when(courseRepository.existsByCourseIdAndInstructor_InstructorId(course.getCourseId(), "INST1"))
                .thenReturn(true);

        boolean result = enrollmentService.isInstructorOfCourse("INST1", course.getCourseId());

        assertThat(result).isTrue();
    }

    @Test
    void getCoursesByStudentId_success()
    {
        Page<Enrollment> page = new PageImpl<>(List.of(enrollment));
        when(enrollmentRepository.findByStudent_StudentId(eq(student.getStudentId()), any(Pageable.class)))
                .thenReturn(page);

        var result = enrollmentService.getCoursesByStudentId(student.getStudentId(), new PageRequestDTO(0, 10, "createdAt", "asc"));

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getCourseId()).isEqualTo(course.getCourseId());
    }
}
