package com.example.demo.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.bind.annotation.RequestAttribute;
import com.example.demo.entity.User;
import com.example.demo.dto.ApiResponse;
import com.example.demo.dto.HearingRequestDTO;
import com.example.demo.dto.HearingResponseDTO;
import com.example.demo.service.HearingService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/hearings")
public class HearingController {

    private final HearingService hearingService;

    public HearingController(HearingService hearingService) {
        this.hearingService = hearingService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<HearingResponseDTO>> createHearing(
            @RequestAttribute("currentUser") User user,
            @Valid @RequestBody HearingRequestDTO request) {
        HearingResponseDTO created = hearingService.createHearing(request, user.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(created, "Hearing created successfully"));
    }

    @GetMapping("/case/{caseId}")
    public ResponseEntity<ApiResponse<List<HearingResponseDTO>>> getHearingsByCase(
            @PathVariable Long caseId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        return ResponseEntity.ok(
                ApiResponse.success(hearingService.getHearingsByCaseId(caseId, startDate, endDate)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<HearingResponseDTO>> updateHearing(
            @PathVariable Long id, @Valid @RequestBody HearingRequestDTO request) {
        return ResponseEntity.ok(
                ApiResponse.success(hearingService.updateHearing(id, request), "Hearing updated successfully"));
    }
}
