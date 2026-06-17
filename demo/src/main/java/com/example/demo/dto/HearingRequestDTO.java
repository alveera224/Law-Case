package com.example.demo.dto;

import java.time.LocalDateTime;

import com.example.demo.entity.HearingStatus;

import jakarta.validation.constraints.NotNull;

public class HearingRequestDTO {

    @NotNull(message = "Hearing date is required")
    private LocalDateTime hearingDate;

    private String courtName;

    private String judgeName;

    private String remarks;

    private HearingStatus status;

    @NotNull(message = "Case ID is required")
    private Long caseId;

    public LocalDateTime getHearingDate() {
        return hearingDate;
    }

    public void setHearingDate(LocalDateTime hearingDate) {
        this.hearingDate = hearingDate;
    }

    public String getCourtName() {
        return courtName;
    }

    public void setCourtName(String courtName) {
        this.courtName = courtName;
    }

    public String getJudgeName() {
        return judgeName;
    }

    public void setJudgeName(String judgeName) {
        this.judgeName = judgeName;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public HearingStatus getStatus() {
        return status;
    }

    public void setStatus(HearingStatus status) {
        this.status = status;
    }

    public Long getCaseId() {
        return caseId;
    }

    public void setCaseId(Long caseId) {
        this.caseId = caseId;
    }
}
