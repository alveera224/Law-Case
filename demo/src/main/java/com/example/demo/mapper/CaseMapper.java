package com.example.demo.mapper;

import org.springframework.stereotype.Component;

import com.example.demo.dto.CaseRequestDTO;
import com.example.demo.dto.CaseResponseDTO;
import com.example.demo.entity.CaseStatus;
import com.example.demo.entity.Client;
import com.example.demo.entity.Lawyer;
import com.example.demo.entity.LegalCase;

@Component
public class CaseMapper {

    public void updateEntity(CaseRequestDTO request, LegalCase legalCase, Client client, Lawyer lawyer) {
        legalCase.setCaseTitle(request.getCaseTitle());
        legalCase.setCaseNumber(request.getCaseNumber());
        legalCase.setCaseType(request.getCaseType());
        legalCase.setDescription(request.getDescription());
        legalCase.setFilingDate(request.getFilingDate());
        legalCase.setNextHearingDate(request.getNextHearingDate());
        legalCase.setClient(client);
        legalCase.setLawyer(lawyer);

        if (request.getStatus() != null) {
            legalCase.setStatus(request.getStatus());
        } else if (legalCase.getStatus() == null) {
            legalCase.setStatus(CaseStatus.OPEN);
        }
    }

    public CaseResponseDTO toResponse(LegalCase legalCase) {
        CaseResponseDTO response = new CaseResponseDTO();
        response.setId(legalCase.getId());
        response.setCaseTitle(legalCase.getCaseTitle());
        response.setCaseNumber(legalCase.getCaseNumber());
        response.setCaseType(legalCase.getCaseType());
        response.setDescription(legalCase.getDescription());
        response.setStatus(legalCase.getStatus());
        response.setFilingDate(legalCase.getFilingDate());
        response.setNextHearingDate(legalCase.getNextHearingDate());
        response.setClientId(legalCase.getClient().getId());
        response.setClientName(legalCase.getClient().getFullName());
        response.setLawyerId(legalCase.getLawyer().getId());
        response.setLawyerName(legalCase.getLawyer().getFullName());
        response.setCreatedAt(legalCase.getCreatedAt());
        response.setUpdatedAt(legalCase.getUpdatedAt());
        return response;
    }
}
