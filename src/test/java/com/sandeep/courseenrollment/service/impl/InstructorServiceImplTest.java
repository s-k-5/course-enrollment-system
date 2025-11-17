package com.sandeep.courseenrollment.service.impl;

import com.sandeep.courseenrollment.dto.common.PageRequestDTO;
import com.sandeep.courseenrollment.dto.common.PagedResponseDTO;
import com.sandeep.courseenrollment.dto.instructor.InstructorRequestDTO;
import com.sandeep.courseenrollment.dto.instructor.InstructorResponseDTO;
import com.sandeep.courseenrollment.entity.AuthUser;
import com.sandeep.courseenrollment.entity.Instructor;
import com.sandeep.courseenrollment.entity.Role;
import com.sandeep.courseenrollment.enums.AuthUserStatus;
import com.sandeep.courseenrollment.enums.RoleName;
import com.sandeep.courseenrollment.exception.ResourceNotFoundException;
import com.sandeep.courseenrollment.repository.InstructorRepository;
import com.sandeep.courseenrollment.repository.RoleRepository;
import com.sandeep.courseenrollment.repository.AuthUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.*;

import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InstructorServiceImplTest
{

    @Mock
    private InstructorRepository instructorRepository;

    @Mock
    private AuthUserRepository authUserRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @InjectMocks
    private InstructorServiceImpl instructorService;

    private InstructorRequestDTO requestDTO;
    private Role role;
    private AuthUser authUser;
    private Instructor instructor;

    @BeforeEach
    void setUp()
    {
        MockitoAnnotations.openMocks(this);

        role = Role.builder()
                .id(1L)
                .roleName(RoleName.ROLE_INSTRUCTOR)
                .build();

        requestDTO = InstructorRequestDTO.builder()
                .name("John Doe")
                .mobile("9876543210")
                .email("john@example.com")
                .specialization("Computer Science")
                .password("StrongPass@123")
                .build();

        authUser = AuthUser.builder()
                .id(1L)
                .userName("1234567890")
                .password("encodedPassword")
                .role(role)
                .authUserStatus(AuthUserStatus.ACTIVE)
                .build();

        instructor = Instructor.builder()
                .id(1L)
                .instructorId("1234567890")
                .name(requestDTO.getName())
                .mobile(requestDTO.getMobile())
                .email(requestDTO.getEmail())
                .specialization(requestDTO.getSpecialization())
                .joiningDate(LocalDate.now())
                .authUser(authUser)
                .build();
    }

//    @Test
//    void testRegisterInstructor_Success() {
//        when(instructorRepository.existsByMobile(requestDTO.getMobile())).thenReturn(false);
//        when(instructorRepository.existsByEmail(requestDTO.getEmail())).thenReturn(false);
//        when(roleRepository.findByRoleName(RoleName.ROLE_INSTRUCTOR)).thenReturn(Optional.of(role));
//        when(passwordEncoder.encode(requestDTO.getPassword())).thenReturn("encodedPassword");
//        when(authUserRepository.save(any(AuthUser.class))).thenReturn(authUser);
//        when(instructorRepository.save(any(Instructor.class))).thenReturn(instructor);
//
//        InstructorResponseDTO response = instructorService.registerInstructor(requestDTO);
//
//        assertNotNull(response);
//        assertEquals("John Doe", response.getName());
//        assertEquals("9876543210", response.getMobile());
//        assertEquals("john@example.com", response.getEmail());
//        assertEquals("Computer Science", response.getSpecialization());
//
//        verify(authUserRepository, times(1)).save(any(AuthUser.class));
//        verify(instructorRepository, times(1)).save(any(Instructor.class));
//    }
//
//    @Test
//    void testRegisterInstructor_MobileAlreadyExists() {
//        when(instructorRepository.existsByMobile(requestDTO.getMobile())).thenReturn(true);
//
//        assertThrows(ResourceAlreadyExistsException.class,
//                () -> instructorService.registerInstructor(requestDTO));
//
//        verify(instructorRepository, never()).save(any());
//        verify(authUserRepository, never()).save(any());
//    }

    @Test
    void testGetInstructorById_Success()
    {
        when(instructorRepository.findByInstructorId("1234567890")).thenReturn(Optional.of(instructor));

        InstructorResponseDTO response = instructorService.getInstructorById("1234567890");

        assertEquals("John Doe", response.getName());
        assertEquals("9876543210", response.getMobile());
    }

    @Test
    void testGetInstructorById_NotFound()
    {
        when(instructorRepository.findByInstructorId("999")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> instructorService.getInstructorById("999"));
    }

    @Test
    void testGetAllInstructors()
    {
        Page<Instructor> page = new PageImpl<>(List.of(instructor));
        when(instructorRepository.findAll(any(Pageable.class))).thenReturn(page);

        PageRequestDTO pageRequestDTO = PageRequestDTO.builder()
                .page(0)
                .size(10)
                .build();

        PagedResponseDTO<InstructorResponseDTO> response = instructorService.getAllInstructors(pageRequestDTO);

        assertNotNull(response);
        assertEquals(1, response.getContent().size());
        assertEquals("John Doe", response.getContent().get(0).getName());
    }

    @Test
    void testUpdateInstructor_Success()
    {
        InstructorRequestDTO updateRequest = InstructorRequestDTO.builder()
                .name("John Updated")
                .mobile("9876543211")
                .email("john.updated@example.com")
                .specialization("AI")
                .password("NewPass@123")
                .build();

        when(instructorRepository.findByInstructorId("1234567890")).thenReturn(Optional.of(instructor));
        when(instructorRepository.existsByMobile(updateRequest.getMobile())).thenReturn(false);
        when(instructorRepository.existsByEmail(updateRequest.getEmail())).thenReturn(false);
        when(instructorRepository.save(any(Instructor.class))).thenReturn(instructor);

        InstructorResponseDTO response = instructorService.updateInstructor("1234567890", updateRequest);

        assertEquals("John Updated", response.getName());
        assertEquals("9876543211", response.getMobile());
        assertEquals("john.updated@example.com", response.getEmail());
    }

//    @Test
//    void testDeleteInstructor_Success() {
//        when(instructorRepository.findByInstructorId("1234567890")).thenReturn(Optional.of(instructor));
//
//        ResponseDTO response = instructorService.deleteInstructor("1234567890");
//
//        assertEquals("200", response.getStatusCode());
//        assertEquals("Instructor deleted successfully.", response.getStatusMessage());
//
//        verify(instructorRepository, times(1)).delete(instructor);
//    }

    @Test
    void testGetInstructorByMobile_Success()
    {
        when(instructorRepository.findByMobile("9876543210")).thenReturn(Optional.of(instructor));

        InstructorResponseDTO response = instructorService.getInstructorByMobile("9876543210");

        assertEquals("John Doe", response.getName());
    }

    @Test
    void testGetInstructorByEmail_Success()
    {
        when(instructorRepository.findByEmail("john@example.com")).thenReturn(Optional.of(instructor));

        InstructorResponseDTO response = instructorService.getInstructorByEmail("john@example.com");

        assertEquals("John Doe", response.getName());
    }
}
