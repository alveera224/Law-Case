package com.example.demo.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.LawyerRequestDTO;
import com.example.demo.dto.LawyerResponseDTO;
import com.example.demo.entity.Lawyer;
import com.example.demo.entity.User;
import com.example.demo.exception.DuplicateResourceException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.mapper.LawyerMapper;
import com.example.demo.repository.LawyerRepository;

@Service
public class LawyerService {

    private final LawyerRepository lawyerRepository;
    private final LawyerMapper lawyerMapper;

    public LawyerService(LawyerRepository lawyerRepository, LawyerMapper lawyerMapper) {
        this.lawyerRepository = lawyerRepository;
        this.lawyerMapper = lawyerMapper;
    }

    @Transactional
    public LawyerResponseDTO createLawyer(LawyerRequestDTO request, Long userId) {
        validateDuplicateEmail(request.getEmail(), null);
        Lawyer lawyer = lawyerMapper.toEntity(request);
        lawyer.setCreatedBy(userId);
        return lawyerMapper.toResponse(saveLawyer(lawyer));
    }

    @Transactional(readOnly = true)
    public List<LawyerResponseDTO> getAllLawyers(String specialization, User user) {
        List<Lawyer> lawyers;
        if (user != null && user.isAdminOrSuperAdmin()) {
            lawyers = (specialization != null && !specialization.isBlank())
                    ? lawyerRepository.findBySpecialization(specialization.trim())
                    : lawyerRepository.findAll();
        } else {
            Long userId = (user != null) ? user.getId() : -1L;
            lawyers = (specialization != null && !specialization.isBlank())
                    ? lawyerRepository.findBySpecializationAndCreatedBy(specialization.trim(), userId)
                    : lawyerRepository.findByCreatedBy(userId);
        }
        return lawyers.stream().map(lawyerMapper::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public LawyerResponseDTO getLawyerById(Long id) {
        return lawyerMapper.toResponse(findLawyerById(id));
    }

    @Transactional
    public LawyerResponseDTO updateLawyer(Long id, LawyerRequestDTO request) {
        Lawyer existingLawyer = findLawyerById(id);
        validateDuplicateEmail(request.getEmail(), id);
        lawyerMapper.updateEntity(request, existingLawyer);
        return lawyerMapper.toResponse(saveLawyer(existingLawyer));
    }

    @Transactional
    public void deleteLawyer(Long id) {
        Lawyer existingLawyer = findLawyerById(id);
        existingLawyer.softDelete();
        lawyerRepository.save(existingLawyer);
    }

    public Lawyer findLawyerById(Long id) {
        return lawyerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lawyer not found with id: " + id));
    }

    private Lawyer saveLawyer(Lawyer lawyer) {
        try {
            return lawyerRepository.save(lawyer);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateResourceException("Lawyer email already exists");
        }
    }

    private void validateDuplicateEmail(String email, Long excludeId) {
        if (lawyerRepository.existsByEmailIgnoreCase(email)) {
            Lawyer existing = lawyerRepository.findAll().stream()
                    .filter(l -> l.getEmail().equalsIgnoreCase(email))
                    .findFirst()
                    .orElse(null);
            if (existing != null && (excludeId == null || !existing.getId().equals(excludeId))) {
                throw new DuplicateResourceException("Lawyer email already exists: " + email);
            }
        }
    }
}
