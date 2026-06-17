package com.example.demo.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.entity.Hearing;
import com.example.demo.entity.HearingStatus;

public interface HearingRepository extends JpaRepository<Hearing, Long> {

    List<Hearing> findByLegalCaseIdOrderByHearingDateAsc(Long caseId);

    long countByStatusAndHearingDateAfter(HearingStatus status, LocalDateTime date);

    long countByCreatedByAndStatusAndHearingDateAfter(Long createdBy, HearingStatus status, LocalDateTime date);

    long countByCreatedByAndHearingDateAfter(Long createdBy, LocalDateTime date);

    List<Hearing> findByLegalCaseIdAndHearingDateGreaterThanEqualOrderByHearingDateAsc(Long caseId, LocalDateTime startDate);

    List<Hearing> findByLegalCaseIdAndHearingDateLessThanEqualOrderByHearingDateAsc(Long caseId, LocalDateTime endDate);

    List<Hearing> findByLegalCaseIdAndHearingDateBetweenOrderByHearingDateAsc(Long caseId, LocalDateTime startDate, LocalDateTime endDate);
}
