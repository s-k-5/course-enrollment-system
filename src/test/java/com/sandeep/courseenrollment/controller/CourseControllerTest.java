package com.sandeep.courseenrollment.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sandeep.courseenrollment.dto.common.PageRequestDTO;
import com.sandeep.courseenrollment.dto.common.PagedResponseDTO;
import com.sandeep.courseenrollment.dto.course.CourseRequestDTO;
import com.sandeep.courseenrollment.dto.course.CourseResponseDTO;
import com.sandeep.courseenrollment.dto.general.ResponseDTO;
import com.sandeep.courseenrollment.dto.student.StudentResponseDTO;
import com.sandeep.courseenrollment.service.CourseService;
import com.sandeep.courseenrollment.service.EnrollmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CourseController.class)
class CourseControllerTest
{

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CourseService courseService;

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private ObjectMapper objectMapper;

    private CourseResponseDTO sampleCourse;
    private StudentResponseDTO sampleStudent;

    @Configuration
    static class Config
    {
        @Bean
        public CourseService courseService()
        {
            return Mockito.mock(CourseService.class);
        }

        @Bean
        public EnrollmentService enrollmentService()
        {
            return Mockito.mock(EnrollmentService.class);
        }
    }

    @BeforeEach
    void setup()
    {
        sampleCourse = buildSampleCourse();
        sampleStudent = buildSampleStudent();
    }

    // --- Helper DTOs ---
    private CourseResponseDTO buildSampleCourse()
    {
        return CourseResponseDTO.builder()
                .courseId("COURSE101")
                .title("Java Masterclass")
                .description("Comprehensive Java course")
                .duration(BigDecimal.valueOf(40))
                .fee(BigDecimal.valueOf(5000))
                .instructorId("INSTRUCTOR123")
                .build();
    }

    private StudentResponseDTO buildSampleStudent()
    {
        return StudentResponseDTO.builder()
                .studentId("STUDENT456")
                .name("Sandeep Kumar")
                .email("sandeep@example.com")
                .mobile("9876543210")
                .dob(LocalDate.of(2000, 5, 15))
                .username("sandeep123")
                .role("ROLE_STUDENT")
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

    @Test
    void testGetCourseByCourseId() throws Exception
    {
        when(courseService.getCourseByCourseId("COURSE101")).thenReturn(sampleCourse);

        mockMvc.perform(get("/api/courses/COURSE101")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseId").value("COURSE101"))
                .andExpect(jsonPath("$.title").value("Java Masterclass"));
    }

    @Test
    void testGetAllCourses() throws Exception
    {
        when(courseService.getAllCourses(any(PageRequestDTO.class)))
                .thenReturn(buildPagedResponse(sampleCourse));

        mockMvc.perform(get("/api/courses")
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].courseId").value("COURSE101"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void testUpdateCourse() throws Exception
    {
        CourseRequestDTO requestDTO = new CourseRequestDTO();
        requestDTO.setTitle("Java Masterclass Updated");
        sampleCourse.setTitle("Java Masterclass Updated");

        when(courseService.updateCourse(any(String.class), any(CourseRequestDTO.class))).thenReturn(sampleCourse);

        mockMvc.perform(put("/api/courses/COURSE101")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java Masterclass Updated"));
    }

    @Test
    void testDeleteCourse() throws Exception
    {
        ResponseDTO responseDTO = ResponseDTO.builder()
                .statusCode("200")
                .statusMessage("Course deleted successfully")
                .build();

        when(courseService.deleteCourse("COURSE101")).thenReturn(responseDTO);

        mockMvc.perform(delete("/api/courses/COURSE101")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value("200"))
                .andExpect(jsonPath("$.statusMessage").value("Course deleted successfully"));
    }

    @Test
    void testGetCourseByTitle() throws Exception
    {
        when(courseService.getCourseByTitle("Java Masterclass")).thenReturn(sampleCourse);

        mockMvc.perform(get("/api/courses/title/Java Masterclass")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java Masterclass"));
    }

    @Test
    void testSearchByTitle() throws Exception
    {
        when(courseService.searchByTitle(any(String.class), any(PageRequestDTO.class)))
                .thenReturn(buildPagedResponse(sampleCourse));

        mockMvc.perform(get("/api/courses/search/java")
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Java Masterclass"));
    }

    @Test
    void testGetCoursesByDuration() throws Exception
    {
        when(courseService.findByDuration(any(BigDecimal.class), any(PageRequestDTO.class)))
                .thenReturn(buildPagedResponse(sampleCourse));

        mockMvc.perform(get("/api/courses/duration/40")
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].duration").value(40));
    }

    @Test
    void testGetCoursesByFeeRange() throws Exception
    {
        when(courseService.findByFeeRange(any(BigDecimal.class), any(BigDecimal.class), any(PageRequestDTO.class)))
                .thenReturn(buildPagedResponse(sampleCourse));

        mockMvc.perform(get("/api/courses/fee-range/1000/5000")
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].fee").value(5000));
    }

    @Test
    void testGetCoursesByInstructorId() throws Exception
    {
        when(courseService.getCoursesByInstructorId(any(String.class), any(PageRequestDTO.class)))
                .thenReturn(buildPagedResponse(sampleCourse));

        mockMvc.perform(get("/api/courses/instructors/INSTRUCTOR123")
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].instructorId").value("INSTRUCTOR123"));
    }

    @Test
    void testGetCoursesByStudentId() throws Exception
    {
        when(enrollmentService.getCoursesByStudentId(any(String.class), any(PageRequestDTO.class)))
                .thenReturn(buildPagedResponse(sampleCourse));

        mockMvc.perform(get("/api/courses/students/STUDENT456")
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].courseId").value("COURSE101"));
    }

    @Test
    void testGetStudentsByCourseId() throws Exception
    {
        when(courseService.getStudentsByCourseId(any(String.class), any(PageRequestDTO.class)))
                .thenReturn(buildPagedResponse(sampleStudent));

        mockMvc.perform(get("/api/courses/COURSE101/students")
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].studentId").value("STUDENT456"));
    }
}
