package com.examprep.controller;

import com.examprep.dto.response.ApiResponse;
import com.examprep.dto.response.DashboardResponse;
import com.examprep.dto.response.SubjectAnalyticsResponse;
import com.examprep.security.SecurityUtils;
import com.examprep.service.AnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardResponse>> dashboard() {
        return ResponseEntity.ok(ApiResponse.ok(analyticsService.getDashboard(SecurityUtils.getCurrentUserId())));
    }

    @GetMapping("/subject/{subjectId}")
    public ResponseEntity<ApiResponse<SubjectAnalyticsResponse>> subjectAnalytics(@PathVariable Long subjectId) {
        return ResponseEntity.ok(ApiResponse.ok(
                analyticsService.getSubjectAnalytics(SecurityUtils.getCurrentUserId(), subjectId)));
    }
}
