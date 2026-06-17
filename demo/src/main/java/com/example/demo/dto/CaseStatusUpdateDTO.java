package com.example.demo.dto;

import java.time.LocalDateTime;

import com.example.demo.entity.CaseStatus;

import jakarta.validation.constraints.NotNull;

public class CaseStatusUpdateDTO {

    @NotNull(message = "Status is required")
    private CaseStatus status;

    public CaseStatus getStatus() {
        return status;
    }

    public void setStatus(CaseStatus status) {
        this.status = status;
    }
}
