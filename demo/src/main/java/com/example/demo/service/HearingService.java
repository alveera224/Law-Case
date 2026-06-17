package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.HearingRequestDTO;
import com.example.demo.dto.HearingResponseDTO;
import com.example.demo.entity.Hearing;
import com.example.demo.entity.LegalCase;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.mapper.HearingMapper;
import com.example.demo.repository.HearingRepository;

@Service
public class HearingService {

    private final HearingRepository hearingRepository;
    private final CaseService caseService;
    private final HearingMapper hearingMapper;

    public HearingService(HearingRepository hearingRepository, CaseService caseService,
            HearingMapper hearingMapper) {
        this.hearingRepository = hearingRepository;
        this.caseService = caseService;
        this.hearingMapper = hearingMapper;
    }

    @Transactional
    public HearingResponseDTO createHearing(HearingRequestDTO request, Long userId) {
        Hearing hearing = new Hearing();
        LegalCase legalCase = caseService.findCaseById(request.getCaseId());
        hearingMapper.updateEntity(request, hearing, legalCase);
        hearing.setCreatedBy(userId);
        return hearingMapper.toResponse(hearingRepository.save(hearing));
    }

    @Transactional(readOnly = true)
    public List<HearingResponseDTO> getHearingsByCaseId(Long caseId, LocalDateTime startDate,
            LocalDateTime endDate) {
        caseService.findCaseById(caseId);
        List<Hearing> hearings;
        if (startDate != null && endDate != null) {
            hearings = hearingRepository.findByLegalCaseIdAndHearingDateBetweenOrderByHearingDateAsc(caseId, startDate, endDate);
        } else if (startDate != null) {
            hearings = hearingRepository.findByLegalCaseIdAndHearingDateGreaterThanEqualOrderByHearingDateAsc(caseId, startDate);
        } else if (endDate != null) {
            hearings = hearingRepository.findByLegalCaseIdAndHearingDateLessThanEqualOrderByHearingDateAsc(caseId, endDate);
        } else {
            hearings = hearingRepository.findByLegalCaseIdOrderByHearingDateAsc(caseId);
        }
        return hearings.stream().map(hearingMapper::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public HearingResponseDTO updateHearing(Long id, HearingRequestDTO request) {
        Hearing existingHearing = findHearingById(id);
        LegalCase legalCase = caseService.findCaseById(request.getCaseId());
        hearingMapper.updateEntity(request, existingHearing, legalCase);
        return hearingMapper.toResponse(hearingRepository.save(existingHearing));
    }

    private Hearing findHearingById(Long id) {
        return hearingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hearing not found with id: " + id));
    }
}
