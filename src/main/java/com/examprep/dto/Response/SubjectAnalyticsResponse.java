package com.examprep.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record SubjectAnalyticsResponse(
        Long subjectId,
        String subjectName,
        long totalExams,
        long completedExams,
        BigDecimal averageScore,
        double accuracyPercent,
        List<ChapterStat> chapters,
        List<DashboardResponse.ProgressPoint> progressHistory
) {
    public record ChapterStat(
            Long chapterId,
            String chapterName,
            long totalAnswered,
            long correctAnswered,
            double accuracyPercent,
            boolean weak
    ) {}
}
