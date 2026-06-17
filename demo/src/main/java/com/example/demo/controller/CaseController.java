package com.example.demo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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
import com.example.demo.dto.CaseRequestDTO;
import com.example.demo.dto.CaseResponseDTO;
import com.example.demo.dto.CaseStatusUpdateDTO;
import com.example.demo.entity.CaseStatus;
import com.example.demo.service.CaseService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/cases")
public class CaseController {

    private final CaseService caseService;

    public CaseController(CaseService caseService) {
        this.caseService = caseService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CaseResponseDTO>> createCase(
            @RequestAttribute("currentUser") User user,
            @Valid @RequestBody CaseRequestDTO request) {
        CaseResponseDTO created = caseService.createCase(request, user.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(created, "Case created successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CaseResponseDTO>>> getAllCases(
            @RequestAttribute("currentUser") User user,
            @RequestParam(required = false) CaseStatus status,
            @RequestParam(required = false) String caseType,
            @RequestParam(required = false) Long lawyerId,
            @RequestParam(required = false) Long clientId) {
        return ResponseEntity.ok(
                ApiResponse.success(caseService.getAllCases(status, caseType, lawyerId, clientId, user)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CaseResponseDTO>> getCaseById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(caseService.getCaseById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CaseResponseDTO>> updateCase(
            @PathVariable Long id, @Valid @RequestBody CaseRequestDTO request) {
        return ResponseEntity.ok(
                ApiResponse.success(caseService.updateCase(id, request), "Case updated successfully"));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<CaseResponseDTO>> updateCaseStatus(
            @PathVariable Long id, @Valid @RequestBody CaseStatusUpdateDTO statusUpdate) {
        return ResponseEntity.ok(
                ApiResponse.success(caseService.updateCaseStatus(id, statusUpdate), "Case status updated"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCase(@PathVariable Long id) {
        caseService.deleteCase(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Case deleted successfully"));
    }
}
