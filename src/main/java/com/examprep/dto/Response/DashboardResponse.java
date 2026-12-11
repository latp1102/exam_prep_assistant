package com.examprep.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record DashboardResponse(
        long totalSubjects,
        long totalMaterials,
        long totalQuestions,
        long totalExams,
        long completedExams,
        BigDecimal averageScore,
        double completionRate,
        List<ProgressPoint> progressHistory,
        List<WeakTopicItem> weakTopics,
        List<StudyRecommendation> recommendations
) {
    public record ProgressPoint(
            Long examId,
            String title,
            String subjectName,
            BigDecimal score,
            LocalDateTime submittedAt
    ) {}

    public record WeakTopicItem(
            Long subjectId,
            String subjectName,
            Long chapterId,
            String chapterName,
            long totalAnswered,
            long correctAnswered,
            double accuracyPercent
    ) {}

    public record StudyRecommendation(
            Long subjectId,
            Long chapterId,
            String topicName,
            String advice,
            int suggestedQuestionCount
    ) {}
}
