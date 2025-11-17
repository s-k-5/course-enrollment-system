package com.sandeep.courseenrollment.service.impl;

import com.sandeep.courseenrollment.dto.common.PageRequestDTO;
import com.sandeep.courseenrollment.dto.common.PagedResponseDTO;
import com.sandeep.courseenrollment.dto.student.StudentRequestDTO;
import com.sandeep.courseenrollment.dto.student.StudentResponseDTO;
import com.sandeep.courseenrollment.entity.AuthUser;
import com.sandeep.courseenrollment.entity.Role;
import com.sandeep.courseenrollment.entity.Student;
import com.sandeep.courseenrollment.enums.RoleName;
import com.sandeep.courseenrollment.exception.ResourceNotFoundException;
import com.sandeep.courseenrollment.repository.RoleRepository;
import com.sandeep.courseenrollment.repository.StudentRepository;
import com.sandeep.courseenrollment.repository.AuthUserRepository;
import com.sandeep.courseenrollment.util.PaginationUtil;
import com.sandeep.courseenrollment.util.TestUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.*;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class StudentServiceImplTest
{

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private AuthUserRepository authUserRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @InjectMocks
    private StudentServiceImpl studentService;

    private Role studentRole;
    private AuthUser authUser;
    private Student student;
    private StudentRequestDTO requestDTO;

    @BeforeEach
    void setUp()
    {
        MockitoAnnotations.openMocks(this);

        studentRole = TestUtil.createInstructorRole(); // we can create separate TestUtil.createStudentRole() if needed
        studentRole.setRoleName(RoleName.ROLE_STUDENT);

        requestDTO = StudentRequestDTO.builder()
                .name("John Student")
                .mobile("9876543211")
                .email("student@example.com")
                .dob(LocalDate.of(2000, 5, 15))
                .password("StrongPass@123")
                .build();

        authUser = TestUtil.createUser("1234567890", studentRole);
        student = Student.builder()
                .id(1L)
                .studentId("1234567890")
                .name(requestDTO.getName())
                .mobile(requestDTO.getMobile())
                .email(requestDTO.getEmail())
                .dob(requestDTO.getDob())
                .authUser(authUser)
                .build();
    }

//    @Test
//    void testRegisterStudent_Success() {
//        when(studentRepository.existsByMobile(requestDTO.getMobile())).thenReturn(false);
//        when(studentRepository.existsByEmail(requestDTO.getEmail())).thenReturn(false);
//        when(roleRepository.findByRoleName(RoleName.ROLE_STUDENT)).thenReturn(Optional.of(studentRole));
//        when(passwordEncoder.encode(requestDTO.getPassword())).thenReturn("encodedPassword");
//        when(authUserRepository.save(any(AuthUser.class))).thenReturn(authUser);
//        when(studentRepository.save(any(Student.class))).thenReturn(student);
//
//        StudentResponseDTO response = studentService.registerStudent(requestDTO);
//
//        assertThat(response).isNotNull();
//        assertThat(response.getName()).isEqualTo("John Student");
//        assertThat(response.getMobile()).isEqualTo("9876543211");
//        assertThat(response.getEmail()).isEqualTo("student@example.com");
//
//        verify(authUserRepository, times(1)).save(any(AuthUser.class));
//        verify(studentRepository, times(1)).save(any(Student.class));
//    }

//    @Test
//    void testRegisterStudent_MobileAlreadyExists() {
//        when(studentRepository.existsByMobile(requestDTO.getMobile())).thenReturn(true);
//        assertThrows(ResourceAlreadyExistsException.class, () -> studentService.registerStudent(requestDTO));
//    }

    @Test
    void testGetStudentByStudentId_Success()
    {
        when(studentRepository.findByStudentId("1234567890")).thenReturn(Optional.of(student));

        StudentResponseDTO response = studentService.getStudentByStudentId("1234567890");

        assertThat(response.getName()).isEqualTo("John Student");
    }

    @Test
    void testGetStudentByStudentId_NotFound()
    {
        when(studentRepository.findByStudentId("123")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> studentService.getStudentByStudentId("123"));
    }

    @Test
    void testGetAllStudents()
    {
        Pageable pageable = PaginationUtil.toPageable(new PageRequestDTO(0, 10), "createdAt");
        Page<Student> page = new PageImpl<>(java.util.List.of(student));
        when(studentRepository.findAll(pageable)).thenReturn(page);

        PagedResponseDTO<StudentResponseDTO> response = studentService.getAllStudents(new PageRequestDTO(0, 10));

        assertThat(response.getContent()).hasSize(1);
        assertThat(response.getContent().get(0).getName()).isEqualTo("John Student");
    }

    @Test
    void testUpdateStudent_Success()
    {
        when(studentRepository.findByStudentId("1234567890")).thenReturn(Optional.of(student));
        when(studentRepository.existsByMobile(requestDTO.getMobile())).thenReturn(false);
        when(studentRepository.existsByEmail(requestDTO.getEmail())).thenReturn(false);
        when(studentRepository.save(any(Student.class))).thenReturn(student);

        StudentResponseDTO response = studentService.updateStudent("1234567890", requestDTO);

        assertThat(response.getName()).isEqualTo("John Student");
    }

//    @Test
//    void testDeleteStudent_Success() {
//        when(studentRepository.findByStudentId("1234567890")).thenReturn(Optional.of(student));
//
//        ResponseDTO response = studentService.deleteStudent("1234567890");
//
//        assertThat(response.getStatusCode()).isEqualTo("200");
//        verify(studentRepository, times(1)).delete(student);
//    }

    @Test
    void testGetStudentByMobile_Success()
    {
        when(studentRepository.findByMobile(student.getMobile())).thenReturn(Optional.of(student));

        StudentResponseDTO response = studentService.getStudentByMobile(student.getMobile());

        assertThat(response.getName()).isEqualTo("John Student");
    }

    @Test
    void testGetStudentByEmail_Success()
    {
        when(studentRepository.findByEmail(student.getEmail())).thenReturn(Optional.of(student));

        StudentResponseDTO response = studentService.getStudentByEmail(student.getEmail());

        assertThat(response.getName()).isEqualTo("John Student");
    }

}
