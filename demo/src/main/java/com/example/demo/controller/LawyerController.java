package com.example.demo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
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
import com.example.demo.dto.LawyerRequestDTO;
import com.example.demo.dto.LawyerResponseDTO;
import com.example.demo.service.LawyerService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/lawyers")
public class LawyerController {

    private final LawyerService lawyerService;

    public LawyerController(LawyerService lawyerService) {
        this.lawyerService = lawyerService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<LawyerResponseDTO>> createLawyer(
            @RequestAttribute("currentUser") User user,
            @Valid @RequestBody LawyerRequestDTO request) {
        LawyerResponseDTO created = lawyerService.createLawyer(request, user.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(created, "Lawyer created successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<LawyerResponseDTO>>> getAllLawyers(
            @RequestAttribute("currentUser") User user,
            @RequestParam(required = false) String specialization) {
        return ResponseEntity.ok(ApiResponse.success(lawyerService.getAllLawyers(specialization, user)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LawyerResponseDTO>> getLawyerById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(lawyerService.getLawyerById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<LawyerResponseDTO>> updateLawyer(
            @PathVariable Long id, @Valid @RequestBody LawyerRequestDTO request) {
        return ResponseEntity.ok(
                ApiResponse.success(lawyerService.updateLawyer(id, request), "Lawyer updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteLawyer(@PathVariable Long id) {
        lawyerService.deleteLawyer(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Lawyer deleted successfully"));
    }
}
