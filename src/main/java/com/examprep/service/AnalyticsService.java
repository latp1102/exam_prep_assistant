package com.examprep.service;

import com.examprep.dto.response.DashboardResponse;
import com.examprep.dto.response.SubjectAnalyticsResponse;

public interface AnalyticsService {
    DashboardResponse getDashboard(Long userId);
    SubjectAnalyticsResponse getSubjectAnalytics(Long userId, Long subjectId);
}
