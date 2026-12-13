package com.examprep.dto.response;

import java.util.List;

public record AdminDashboardResponse(
        long totalUsers,
        long activeUsers,
        long lockedUsers,
        long administratorCount,
        long registrationsLast7Days,
        List<AuditLogResponse> recentAuditLogs
) {}
