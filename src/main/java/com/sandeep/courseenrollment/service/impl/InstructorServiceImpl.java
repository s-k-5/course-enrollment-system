package com.sandeep.courseenrollment.service.impl;

import com.sandeep.courseenrollment.dto.common.PageRequestDTO;
import com.sandeep.courseenrollment.dto.common.PagedResponseDTO;
import com.sandeep.courseenrollment.dto.instructor.InstructorRequestDTO;
import com.sandeep.courseenrollment.dto.instructor.InstructorResponseDTO;
import com.sandeep.courseenrollment.entity.AuthUser;
import com.sandeep.courseenrollment.entity.Instructor;
import com.sandeep.courseenrollment.exception.ResourceAlreadyExistsException;
import com.sandeep.courseenrollment.exception.ResourceNotFoundException;
import com.sandeep.courseenrollment.mapper.InstructorMapper;
import com.sandeep.courseenrollment.repository.InstructorRepository;
import com.sandeep.courseenrollment.repository.RoleRepository;
import com.sandeep.courseenrollment.repository.AuthUserRepository;
import com.sandeep.courseenrollment.service.InstructorService;
import com.sandeep.courseenrollment.util.PaginationUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of {@link InstructorService}.
 * Handles all business logic for Instructor entity including:
 * - Registration of new instructors with unique instructorId
 * - Update of instructor details with validation for mobile and email uniqueness
 * - Retrieval of instructor details by ID, mobile, or email
 * - Deletion of instructor records
 * - Pagination support for fetching multiple instructors
 * - Integration with {@link AuthUser} entity for authentication and role assignment
 *
 * <p>Uses {@link InstructorRepository}, {@link AuthUserRepository}, and {@link RoleRepository}
 * for database operations and {@link InstructorMapper} for DTO conversions.</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class InstructorServiceImpl implements InstructorService {

    private final InstructorRepository instructorRepository;

    @Override
    @Transactional(readOnly = true)
    public InstructorResponseDTO getInstructorById(String instructorId) {
        log.info("Fetching instructor with ID: {}", instructorId);
        Instructor instructor = instructorRepository.findByInstructorId(instructorId)
                .orElseThrow(() -> new ResourceNotFoundException("Instructor not found with ID: " + instructorId));
        return InstructorMapper.toDTO(instructor);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponseDTO<InstructorResponseDTO> getAllInstructors(PageRequestDTO pageReq) {
        log.info("Fetching all instructors");
        Pageable pageable = PaginationUtil.toPageable(pageReq, "createdAt"); // or "name"
        Page<Instructor> page = instructorRepository.findAll(pageable);
        return PaginationUtil.toPagedResponse(page, InstructorMapper::toDTO);
    }

    @Override
    public InstructorResponseDTO updateInstructor(String instructorId, InstructorRequestDTO requestDTO) {
        log.info("Updating instructor with ID: {}", instructorId);
        Instructor existing = instructorRepository.findByInstructorId(instructorId)
                .orElseThrow(() -> new ResourceNotFoundException("Instructor not found with ID: " + instructorId));
        if (!existing.getMobile().equals(requestDTO.getMobile()) &&
                instructorRepository.existsByMobile(requestDTO.getMobile())) {
            throw new ResourceAlreadyExistsException("Mobile number already exists.");
        }
        if (requestDTO.getEmail() != null &&
                !requestDTO.getEmail().equals(existing.getEmail()) &&
                instructorRepository.existsByEmail(requestDTO.getEmail())) {
            throw new ResourceAlreadyExistsException("Email already exists.");
        }
        existing.setName(requestDTO.getName());
        existing.setMobile(requestDTO.getMobile());
        if (requestDTO.getEmail() != null) {
            existing.setEmail(requestDTO.getEmail());
        }
        if (requestDTO.getSpecialization() != null) {
            existing.setSpecialization(requestDTO.getSpecialization());
        }
        Instructor updated = instructorRepository.save(existing);
        return InstructorMapper.toDTO(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public InstructorResponseDTO getInstructorByMobile(String mobile) {
        log.info("Fetching instructor by mobile: {}", mobile);
        Instructor instructor = instructorRepository.findByMobile(mobile)
                .orElseThrow(() -> new ResourceNotFoundException("Instructor not found with mobile: " + mobile));
        return InstructorMapper.toDTO(instructor);
    }

    @Override
    @Transactional(readOnly = true)
    public InstructorResponseDTO getInstructorByEmail(String email) {
        log.info("Fetching instructor with email: {}", email);
        Instructor instructor = instructorRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Instructor not found with email: " + email));
        return InstructorMapper.toDTO(instructor);
    }

}
