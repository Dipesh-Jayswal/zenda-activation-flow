package com.zenda.activation.controller;

import com.zenda.activation.dto.DashboardResponse;
import com.zenda.activation.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/{studentId}")
    public ResponseEntity<DashboardResponse> getDashboard(@PathVariable Long studentId) {
        return ResponseEntity.ok(dashboardService.getDashboardByStudentId(studentId));
    }
}
