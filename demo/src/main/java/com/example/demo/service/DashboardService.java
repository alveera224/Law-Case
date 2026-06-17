package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.CaseResponseDTO;
import com.example.demo.dto.DashboardStatsDTO;
import com.example.demo.entity.CaseStatus;
import com.example.demo.entity.HearingStatus;
import com.example.demo.entity.User;
import com.example.demo.mapper.CaseMapper;
import com.example.demo.repository.CaseRepository;
import com.example.demo.repository.ClientRepository;
import com.example.demo.repository.HearingRepository;
import com.example.demo.repository.LawyerRepository;

@Service
public class DashboardService {

    private static final List<CaseStatus> ACTIVE_STATUSES = Arrays.asList(
            CaseStatus.OPEN, CaseStatus.IN_PROGRESS, CaseStatus.PENDING);

    private final ClientRepository clientRepository;
    private final LawyerRepository lawyerRepository;
    private final CaseRepository caseRepository;
    private final HearingRepository hearingRepository;
    private final CaseMapper caseMapper;

    public DashboardService(ClientRepository clientRepository, LawyerRepository lawyerRepository,
            CaseRepository caseRepository, HearingRepository hearingRepository,
            CaseMapper caseMapper) {
        this.clientRepository = clientRepository;
        this.lawyerRepository = lawyerRepository;
        this.caseRepository = caseRepository;
        this.hearingRepository = hearingRepository;
        this.caseMapper = caseMapper;
    }

    @Transactional(readOnly = true)
    public DashboardStatsDTO getDashboardStats(User user) {
        DashboardStatsDTO stats = new DashboardStatsDTO();
        
        if (user != null && user.isAdminOrSuperAdmin()) {
            stats.setTotalClients(clientRepository.count());
            stats.setTotalLawyers(lawyerRepository.count());
            stats.setTotalCases(caseRepository.count());
            stats.setActiveCases(caseRepository.countByStatusIn(ACTIVE_STATUSES));
            stats.setClosedCases(caseRepository.countByStatus(CaseStatus.CLOSED));
            stats.setUpcomingHearings(
                    hearingRepository.countByStatusAndHearingDateAfter(
                            HearingStatus.SCHEDULED, LocalDateTime.now()));

            List<CaseResponseDTO> recentCases = caseRepository.findTop5ByOrderByCreatedAtDesc().stream()
                    .map(caseMapper::toResponse)
                    .collect(Collectors.toList());
            stats.setRecentCases(recentCases);
        } else {
            Long userId = (user != null) ? user.getId() : -1L;
            stats.setTotalClients(clientRepository.countByCreatedBy(userId));
            stats.setTotalLawyers(lawyerRepository.countByCreatedBy(userId));
            stats.setTotalCases(caseRepository.countByCreatedBy(userId));
            stats.setActiveCases(caseRepository.countByCreatedByAndStatusIn(userId, ACTIVE_STATUSES));
            stats.setClosedCases(caseRepository.countByCreatedByAndStatus(userId, CaseStatus.CLOSED));
            stats.setUpcomingHearings(
                    hearingRepository.countByCreatedByAndStatusAndHearingDateAfter(
                            userId, HearingStatus.SCHEDULED, LocalDateTime.now()));

            List<CaseResponseDTO> recentCases = caseRepository.findTop5ByCreatedByOrderByCreatedAtDesc(userId).stream()
                    .map(caseMapper::toResponse)
                    .collect(Collectors.toList());
            stats.setRecentCases(recentCases);
        }

        return stats;
    }
}
