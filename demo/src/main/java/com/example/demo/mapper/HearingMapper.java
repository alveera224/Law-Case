package com.example.demo.mapper;

import org.springframework.stereotype.Component;

import com.example.demo.dto.HearingRequestDTO;
import com.example.demo.dto.HearingResponseDTO;
import com.example.demo.entity.Hearing;
import com.example.demo.entity.HearingStatus;
import com.example.demo.entity.LegalCase;

@Component
public class HearingMapper {

    public void updateEntity(HearingRequestDTO request, Hearing hearing, LegalCase legalCase) {
        hearing.setHearingDate(request.getHearingDate());
        hearing.setCourtName(request.getCourtName());
        hearing.setJudgeName(request.getJudgeName());
        hearing.setRemarks(request.getRemarks());
        hearing.setLegalCase(legalCase);

        if (request.getStatus() != null) {
            hearing.setStatus(request.getStatus());
        } else if (hearing.getStatus() == null) {
            hearing.setStatus(HearingStatus.SCHEDULED);
        }
    }

    public HearingResponseDTO toResponse(Hearing hearing) {
        HearingResponseDTO response = new HearingResponseDTO();
        response.setId(hearing.getId());
        response.setHearingDate(hearing.getHearingDate());
        response.setCourtName(hearing.getCourtName());
        response.setJudgeName(hearing.getJudgeName());
        response.setRemarks(hearing.getRemarks());
        response.setStatus(hearing.getStatus());
        response.setCaseId(hearing.getLegalCase().getId());
        response.setCaseTitle(hearing.getLegalCase().getCaseTitle());
        response.setCaseNumber(hearing.getLegalCase().getCaseNumber());
        response.setCreatedAt(hearing.getCreatedAt());
        response.setUpdatedAt(hearing.getUpdatedAt());
        return response;
    }
}
