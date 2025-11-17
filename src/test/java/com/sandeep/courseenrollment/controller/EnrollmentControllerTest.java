package com.sandeep.courseenrollment.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sandeep.courseenrollment.dto.common.PageRequestDTO;
import com.sandeep.courseenrollment.dto.common.PagedResponseDTO;
import com.sandeep.courseenrollment.dto.enrollment.EnrollmentResponseDTO;
import com.sandeep.courseenrollment.dto.general.ResponseDTO;
import com.sandeep.courseenrollment.dto.student.StudentResponseDTO;
import com.sandeep.courseenrollment.dto.course.CourseResponseDTO;
import com.sandeep.courseenrollment.enums.EnrollmentStatus;
import com.sandeep.courseenrollment.service.EnrollmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebMvcTest(EnrollmentController.class)
class EnrollmentControllerTest
{

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private ObjectMapper objectMapper;

    private EnrollmentResponseDTO sampleEnrollmentResponse;

    @Configuration
    static class Config
    {
        @Bean
        public EnrollmentService enrollmentService()
        {
            return Mockito.mock(EnrollmentService.class);
        }
    }

    @BeforeEach
    void setup()
    {
        sampleEnrollmentResponse = buildSampleEnrollmentResponse();
    }

    // --- Helper methods to reduce repetition ---
    private EnrollmentResponseDTO buildSampleEnrollmentResponse()
    {
        StudentResponseDTO student = StudentResponseDTO.builder()
                .studentId("1234567890")
                .name("Sandeep Kumar")
                .mobile("9876543210")
                .email("sandeep@example.com")
                .dob(LocalDate.of(2000, 5, 15))
                .role("ROLE_STUDENT")
                .build();

        CourseResponseDTO course = CourseResponseDTO.builder()
                .courseId("COUR1234")
                .title("Java Backend Development")
                .description("Covers Java, Spring Boot, Hibernate, REST APIs")
                .duration(BigDecimal.valueOf(3.5))
                .fee(BigDecimal.valueOf(14999.50))
                .instructorId("INST1001")
                .instructorName("Instructor Name")
                .build();

        return EnrollmentResponseDTO.builder()
                .enrollmentId("9225852365")
                .student(student)
                .course(course)
                .status(EnrollmentStatus.ENROLLED)
                .enrollmentDate(LocalDate.now())
                .droppedDate(null)
                .build();
    }

    private <T> PagedResponseDTO<T> buildPagedResponse(T contentItem)
    {
        PagedResponseDTO<T> paged = new PagedResponseDTO<>();
        paged.setContent(java.util.List.of(contentItem));
        paged.setPageNumber(0);
        paged.setPageSize(10);
        paged.setTotalElements(1L);
        paged.setTotalPages(1);
        paged.setLast(true);
        return paged;
    }

    // --- Controller tests ---
//    @Test
//    void testEnrollStudent() throws Exception {
//        var requestDTO = new EnrollmentRequestDTO();
//        requestDTO.setStudentId("1234567890");
//        requestDTO.setCourseId("COUR1234");
//
//        when(enrollmentService.enrollStudent(any(EnrollmentRequestDTO.class)))
//                .thenReturn(sampleEnrollmentResponse);
//
//        mockMvc.perform(post("/api/enrollments")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(requestDTO)))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.enrollmentId").value(sampleEnrollmentResponse.getEnrollmentId()));
//    }

    @Test
    void testGetEnrollmentById() throws Exception
    {
        when(enrollmentService.getByEnrollmentId("9225852365"))
                .thenReturn(sampleEnrollmentResponse);

        mockMvc.perform(get("/api/enrollments/9225852365"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enrollmentId").value("9225852365"));
    }

    @Test
    void testGetAllEnrollments() throws Exception
    {
        when(enrollmentService.getAllEnrollments(any(PageRequestDTO.class)))
                .thenReturn(buildPagedResponse(sampleEnrollmentResponse));

        mockMvc.perform(get("/api/enrollments")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].enrollmentId").value("9225852365"));
    }

    @Test
    void testWithdrawEnrollment() throws Exception
    {
        when(enrollmentService.withdrawEnrollment("9225852365"))
                .thenReturn(ResponseDTO.builder()
                        .statusCode("200")
                        .statusMessage("Dropped/Completed from Enrollment Successfully")
                        .build());

        mockMvc.perform(delete("/api/enrollments/9225852365"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value("200"));
    }

    @Test
    void testGetEnrollmentsByStudentId() throws Exception
    {
        when(enrollmentService.getByStudentId(any(), any(PageRequestDTO.class)))
                .thenReturn(buildPagedResponse(sampleEnrollmentResponse));

        mockMvc.perform(get("/api/enrollments/student/1234567890")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].student.studentId").value("1234567890"));
    }

    @Test
    void testGetEnrollmentsByCourseId() throws Exception
    {
        when(enrollmentService.getByCourseId(any(), any(PageRequestDTO.class)))
                .thenReturn(buildPagedResponse(sampleEnrollmentResponse));

        mockMvc.perform(get("/api/enrollments/course/COUR1234")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].course.courseId").value("COUR1234"));
    }
}