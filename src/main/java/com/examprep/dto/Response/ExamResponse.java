package com.examprep.dto.response;

import com.examprep.entity.Exam;
import com.examprep.entity.Question;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ExamResponse(
        Long examId,
        Long subjectId,
        String subjectName,
        String title,
        Question.Difficulty difficulty,
        int totalQuestions,
        int durationMinutes,
        long remainingSeconds,
        Exam.Status status,
        BigDecimal score,
        int correctCount,
        int wrongCount,
        LocalDateTime startedAt,
        LocalDateTime submittedAt,
        List<ExamQuestionItemResponse> questions
) {
    public record ExamQuestionItemResponse(
            Long questionId,
            int questionOrder,
            String content,
            Question.Difficulty difficulty,
            Long chapterId,
            String chapterName,
            Long selectedOptionId,
            boolean flagged,
            Boolean isCorrect,
            String explanation,
            List<ExamOptionResponse> options
    ) {}

    public record ExamOptionResponse(
            Long id,
            String content,
            int optionOrder,
            Boolean isCorrect
    ) {}
}
