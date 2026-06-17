package com.example.demo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.bind.annotation.RequestAttribute;
import com.example.demo.entity.User;
import com.example.demo.dto.ApiResponse;
import com.example.demo.dto.DashboardStatsDTO;
import com.example.demo.service.DashboardService;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<DashboardStatsDTO>> getDashboardStats(@RequestAttribute("currentUser") User user) {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getDashboardStats(user)));
    }
}
