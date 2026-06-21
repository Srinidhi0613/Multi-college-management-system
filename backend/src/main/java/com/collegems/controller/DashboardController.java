package com.collegems.controller;

import com.collegems.dto.response.ApiResponse;
import com.collegems.dto.response.DashboardSummaryResponse;
import com.collegems.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
@Tag(name = "Global Dashboard", description = "Centralized SaaS dashboard analytics across all colleges")
public class DashboardController {

    private final DashboardService dashboardService;

    @Operation(summary = "Get the global dashboard summary",
            description = "Returns totals for colleges, departments, students, faculty, courses, " +
                    "overall attendance/pass percentages, per-college breakdowns, and recent activities.")
    @GetMapping
    public ResponseEntity<ApiResponse<DashboardSummaryResponse>> getGlobalDashboard() {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getGlobalDashboard()));
    }
}
