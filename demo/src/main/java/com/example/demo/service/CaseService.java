package com.example.demo.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.CaseRequestDTO;
import com.example.demo.dto.CaseResponseDTO;
import com.example.demo.dto.CaseStatusUpdateDTO;
import com.example.demo.entity.CaseStatus;
import com.example.demo.entity.Client;
import com.example.demo.entity.Lawyer;
import com.example.demo.entity.LegalCase;
import com.example.demo.entity.User;
import com.example.demo.exception.DuplicateResourceException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.mapper.CaseMapper;
import com.example.demo.repository.CaseRepository;
import com.example.demo.repository.ClientRepository;

@Service
public class CaseService {

    private final CaseRepository caseRepository;
    private final ClientRepository clientRepository;
    private final LawyerService lawyerService;
    private final CaseMapper caseMapper;

    public CaseService(CaseRepository caseRepository, ClientRepository clientRepository,
            LawyerService lawyerService, CaseMapper caseMapper) {
        this.caseRepository = caseRepository;
        this.clientRepository = clientRepository;
        this.lawyerService = lawyerService;
        this.caseMapper = caseMapper;
    }

    @Transactional
    public CaseResponseDTO createCase(CaseRequestDTO request, Long userId) {
        validateDuplicateCaseNumber(request.getCaseNumber(), null);
        LegalCase legalCase = new LegalCase();
        mapAndSave(request, legalCase, userId);
        return caseMapper.toResponse(legalCase);
    }

    @Transactional(readOnly = true)
    public List<CaseResponseDTO> getAllCases(CaseStatus status, String caseType, Long lawyerId, Long clientId, User user) {
        String normalizedCaseType = (caseType != null && !caseType.isBlank()) ? caseType.trim() : null;
        Long createdBy = (user != null && !user.isAdminOrSuperAdmin()) ? user.getId() : null;
        List<LegalCase> cases = caseRepository.findAll(
                CaseRepository.withFilters(status, normalizedCaseType, lawyerId, clientId, createdBy));
        return cases.stream().map(caseMapper::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CaseResponseDTO getCaseById(Long id) {
        return caseMapper.toResponse(findCaseById(id));
    }

    @Transactional
    public CaseResponseDTO updateCase(Long id, CaseRequestDTO request) {
        LegalCase existingCase = findCaseById(id);
        validateDuplicateCaseNumber(request.getCaseNumber(), id);
        mapAndSave(request, existingCase, null);
        return caseMapper.toResponse(existingCase);
    }

    @Transactional
    public CaseResponseDTO updateCaseStatus(Long id, CaseStatusUpdateDTO statusUpdate) {
        LegalCase existingCase = findCaseById(id);
        existingCase.setStatus(statusUpdate.getStatus());
        return caseMapper.toResponse(caseRepository.save(existingCase));
    }

    @Transactional
    public void deleteCase(Long id) {
        LegalCase existingCase = findCaseById(id);
        existingCase.softDelete();
        caseRepository.save(existingCase);
    }

    public LegalCase findCaseById(Long id) {
        return caseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Case not found with id: " + id));
    }

    private void mapAndSave(CaseRequestDTO request, LegalCase legalCase, Long userId) {
        Client client = clientRepository.findById(request.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Client not found with id: " + request.getClientId()));
        Lawyer lawyer = lawyerService.findLawyerById(request.getLawyerId());
        caseMapper.updateEntity(request, legalCase, client, lawyer);
        if (userId != null) {
            legalCase.setCreatedBy(userId);
        }

        try {
            caseRepository.save(legalCase);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateResourceException("Case number already exists");
        }
    }

    private void validateDuplicateCaseNumber(String caseNumber, Long excludeId) {
        if (caseRepository.existsByCaseNumberIgnoreCase(caseNumber)) {
            LegalCase existing = caseRepository.findAll().stream()
                    .filter(c -> c.getCaseNumber().equalsIgnoreCase(caseNumber))
                    .findFirst()
                    .orElse(null);
            if (existing != null && (excludeId == null || !existing.getId().equals(excludeId))) {
                throw new DuplicateResourceException("Case number already exists: " + caseNumber);
            }
        }
    }
}
