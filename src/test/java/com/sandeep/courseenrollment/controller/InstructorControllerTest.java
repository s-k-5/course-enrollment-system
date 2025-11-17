package com.sandeep.courseenrollment.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sandeep.courseenrollment.dto.common.PageRequestDTO;
import com.sandeep.courseenrollment.dto.common.PagedResponseDTO;
import com.sandeep.courseenrollment.dto.instructor.InstructorRequestDTO;
import com.sandeep.courseenrollment.dto.instructor.InstructorResponseDTO;
import com.sandeep.courseenrollment.service.InstructorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class InstructorControllerTest
{

    private MockMvc mockMvc;

    @Mock
    private InstructorService instructorService;

    @InjectMocks
    private InstructorController instructorController;

    private ObjectMapper objectMapper;

    private InstructorRequestDTO instructorRequest;
    private InstructorResponseDTO instructorResponse;

    @BeforeEach
    void setUp()
    {
        MockitoAnnotations.openMocks(this);
        objectMapper = new ObjectMapper();
        mockMvc = MockMvcBuilders.standaloneSetup(instructorController).build();

        instructorRequest = InstructorRequestDTO.builder()
                .name("Sandeep Kumar")
                .email("sandeep@example.com")
                .mobile("9876543210")
                .build();

        instructorResponse = InstructorResponseDTO.builder()
                .instructorId("INST1001")
                .name("Sandeep Kumar")
                .email("sandeep@example.com")
                .mobile("9876543210")
                .build();
    }

    @Test
    void getInstructorById_ShouldReturnInstructor() throws Exception
    {
        when(instructorService.getInstructorById("INST1001"))
                .thenReturn(instructorResponse);

        mockMvc.perform(get("/api/instructors/INST1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.instructorId").value("INST1001"))
                .andExpect(jsonPath("$.firstName").value("Sandeep"));
    }

    @Test
    void getAllInstructors_ShouldReturnPagedResponse() throws Exception
    {
        PagedResponseDTO<InstructorResponseDTO> pagedResponse =
                new PagedResponseDTO<>(
                        List.of(instructorResponse), // content
                        0, // pageNumber
                        10, // pageSize
                        1L, // totalElements
                        1, // totalPages
                        true // last
                );


        when(instructorService.getAllInstructors(any(PageRequestDTO.class)))
                .thenReturn(pagedResponse);

        mockMvc.perform(get("/api/instructors")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].instructorId").value("INST1001"));
    }

    @Test
    void updateInstructor_ShouldReturnUpdatedInstructor() throws Exception
    {
        when(instructorService.updateInstructor(any(String.class), any(InstructorRequestDTO.class)))
                .thenReturn(instructorResponse);

        mockMvc.perform(put("/api/instructors/INST1001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(instructorRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.instructorId").value("INST1001"));
    }

    @Test
    void getInstructorByEmail_ShouldReturnInstructor() throws Exception
    {
        when(instructorService.getInstructorByEmail("sandeep@example.com"))
                .thenReturn(instructorResponse);

        mockMvc.perform(get("/api/instructors/by-email/sandeep@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("sandeep@example.com"));
    }

    @Test
    void getInstructorByMobile_ShouldReturnInstructor() throws Exception
    {
        when(instructorService.getInstructorByMobile("9876543210"))
                .thenReturn(instructorResponse);

        mockMvc.perform(get("/api/instructors/by-mobile/9876543210"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mobile").value("9876543210"));
    }
}
