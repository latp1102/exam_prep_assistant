package com.examprep.dto.response;

import com.examprep.entity.Question;
import java.util.List;

public record AiGeneratePreviewResponse(
        Long subjectId,
        Long materialId,
        Long chapterId,
        List<PreviewQuestion> preview,
        int totalPresented,
        List<String> validationWarnings,
        String note
) {
    public record PreviewQuestion(
            String content,
            List<PreviewOption> options,
            Question.Difficulty difficulty,
            String explanation
    ) {}

    public record PreviewOption(
            String content,
            boolean isCorrect
    ) {}
}
