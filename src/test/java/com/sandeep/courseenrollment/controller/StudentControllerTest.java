package com.sandeep.courseenrollment.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sandeep.courseenrollment.dto.common.PageRequestDTO;
import com.sandeep.courseenrollment.dto.common.PagedResponseDTO;
import com.sandeep.courseenrollment.dto.student.StudentRequestDTO;
import com.sandeep.courseenrollment.dto.student.StudentResponseDTO;
import com.sandeep.courseenrollment.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)
class StudentControllerTest
{

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentService studentService;

    @Autowired
    private ObjectMapper objectMapper;

    private StudentResponseDTO sampleStudent;

    @Configuration
    static class Config
    {
        @Bean
        public StudentService studentService()
        {
            return Mockito.mock(StudentService.class);
        }
    }

    @BeforeEach
    void setup()
    {
        sampleStudent = buildSampleStudent();
    }

    // --- Helper methods ---
    private StudentResponseDTO buildSampleStudent()
    {
        return StudentResponseDTO.builder()
                .studentId("1234567890")
                .username("sandeep123")
                .name("Sandeep Kumar")
                .mobile("9876543210")
                .email("sandeep@example.com")
                .dob(LocalDate.of(2000, 5, 15))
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
    void testGetStudentByStudentId() throws Exception
    {
        when(studentService.getStudentByStudentId("1234567890")).thenReturn(sampleStudent);

        mockMvc.perform(get("/api/students/1234567890"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value("1234567890"))
                .andExpect(jsonPath("$.name").value("Sandeep Kumar"));
    }

    @Test
    void testGetAllStudents() throws Exception
    {
        when(studentService.getAllStudents(any(PageRequestDTO.class)))
                .thenReturn(buildPagedResponse(sampleStudent));

        mockMvc.perform(get("/api/students")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].studentId").value("1234567890"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void testUpdateStudent() throws Exception
    {
        StudentRequestDTO requestDTO = new StudentRequestDTO();
        requestDTO.setName("Sandeep Updated");

        sampleStudent.setName("Sandeep Updated");

        when(studentService.updateStudent(any(String.class), any(StudentRequestDTO.class)))
                .thenReturn(sampleStudent);

        mockMvc.perform(put("/api/students/1234567890")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Sandeep Updated"));
    }

    @Test
    void testGetStudentByMobile() throws Exception
    {
        when(studentService.getStudentByMobile("9876543210")).thenReturn(sampleStudent);

        mockMvc.perform(get("/api/students/by-mobile/9876543210"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mobile").value("9876543210"));
    }

    @Test
    void testGetStudentByEmail() throws Exception
    {
        when(studentService.getStudentByEmail("sandeep@example.com")).thenReturn(sampleStudent);

        mockMvc.perform(get("/api/students/by-email/sandeep@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("sandeep@example.com"));
    }

}
