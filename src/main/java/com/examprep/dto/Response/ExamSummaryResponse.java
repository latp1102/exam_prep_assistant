package com.examprep.dto.response;

import com.examprep.entity.Exam;
import com.examprep.entity.Question;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ExamSummaryResponse(
        Long examId,
        Long subjectId,
        String subjectName,
        String title,
        Question.Difficulty difficulty,
        int totalQuestions,
        int durationMinutes,
        Exam.Status status,
        BigDecimal score,
        int correctCount,
        int wrongCount,
        LocalDateTime startedAt,
        LocalDateTime submittedAt
) {
    public static ExamSummaryResponse from(Exam exam) {
        return new ExamSummaryResponse(
                exam.getId(),
                exam.getSubject().getId(),
                exam.getSubject().getName(),
                exam.getTitle(),
                exam.getDifficulty(),
                exam.getTotalQuestions(),
                exam.getDurationMinutes(),
                exam.getStatus(),
                exam.getScore(),
                exam.getCorrectCount(),
                exam.getWrongCount(),
                exam.getStartedAt(),
                exam.getSubmittedAt()
        );
    }
}
