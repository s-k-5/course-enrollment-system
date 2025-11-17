package com.sandeep.courseenrollment.service.impl;

import com.sandeep.courseenrollment.dto.common.PageRequestDTO;
import com.sandeep.courseenrollment.dto.common.PagedResponseDTO;
import com.sandeep.courseenrollment.dto.student.StudentRequestDTO;
import com.sandeep.courseenrollment.dto.student.StudentResponseDTO;
import com.sandeep.courseenrollment.entity.Student;
import com.sandeep.courseenrollment.exception.ResourceAlreadyExistsException;
import com.sandeep.courseenrollment.exception.ResourceNotFoundException;
import com.sandeep.courseenrollment.mapper.StudentMapper;
import com.sandeep.courseenrollment.repository.StudentRepository;
import com.sandeep.courseenrollment.service.StudentService;
import com.sandeep.courseenrollment.util.PaginationUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of {@link StudentService}.
 * Handles all business logic for Student entity including:
 * - Registration
 * - Update
 * - Retrieval
 * - Deletion
 * - Uniqueness validation
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;

    @Override
    @Transactional(readOnly = true)
    public StudentResponseDTO getStudentByStudentId(String studentId) {
        log.info("Fetching student with studentId: {}", studentId);
        Student student = studentRepository.findByStudentId(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));
        return StudentMapper.toDTO(student);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponseDTO<StudentResponseDTO> getAllStudents(PageRequestDTO pageReq) {
        Pageable pageable = PaginationUtil.toPageable(pageReq, "createdAt"); // or "name"
        Page<Student> page = studentRepository.findAll(pageable);
        return PaginationUtil.toPagedResponse(page, StudentMapper::toDTO);
    }

    @Override
    public StudentResponseDTO updateStudent(String studentId, StudentRequestDTO requestDTO) {
        log.info("Updating student with ID: {}", studentId);

        Student existingStudent = studentRepository.findByStudentId(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));

        // Check if mobile or email is being updated to an existing one
        if (!existingStudent.getMobile().equals(requestDTO.getMobile()) &&
                studentRepository.existsByMobile(requestDTO.getMobile())) {
            throw new ResourceAlreadyExistsException("Mobile number already exists.");
        }
        if (requestDTO.getEmail() != null &&
                !requestDTO.getEmail().equals(existingStudent.getEmail()) &&
                studentRepository.existsByEmail(requestDTO.getEmail())) {
            throw new ResourceAlreadyExistsException("Email already exists.");
        }

        // Update fields
        existingStudent.setName(requestDTO.getName());
        existingStudent.setMobile(requestDTO.getMobile());

        if (requestDTO.getEmail() != null) {
            existingStudent.setEmail(requestDTO.getEmail());
        }

        if (requestDTO.getDob() != null) {
            existingStudent.setDob(requestDTO.getDob());
        }

        Student updatedStudent = studentRepository.save(existingStudent);
        return StudentMapper.toDTO(updatedStudent);
    }


    @Override
    @Transactional(readOnly = true)
    public StudentResponseDTO getStudentByMobile(String mobile) {
        log.info("Fetching student by mobile: {}", mobile);

        Student student = studentRepository.findByMobile(mobile)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with mobile: " + mobile));

        return StudentMapper.toDTO(student);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponseDTO getStudentByEmail(String email) {
        log.info("Fetching student with email: {}", email);

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with email: " + email));

        return StudentMapper.toDTO(student);
    }

}
