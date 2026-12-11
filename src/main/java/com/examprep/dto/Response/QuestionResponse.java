package com.examprep.dto.response;

import com.examprep.entity.Question;
import com.examprep.entity.QuestionOption;
import java.time.LocalDateTime;
import java.util.List;

public record QuestionResponse(
        Long id,
        Long subjectId,
        String subjectName,
        Long chapterId,
        String chapterName,
        Long materialId,
        String content,
        String explanation,
        Question.Difficulty difficulty,
        Question.Source source,
        Question.Status status,
        List<QuestionOptionResponse> options,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public record QuestionOptionResponse(
            Long id,
            String content,
            boolean isCorrect,
            int optionOrder
    ) {
        public static QuestionOptionResponse from(QuestionOption opt) {
            return new QuestionOptionResponse(opt.getId(), opt.getContent(), opt.isCorrect(), opt.getOptionOrder());
        }
    }

    public static QuestionResponse from(Question q) {
        return new QuestionResponse(
                q.getId(),
                q.getSubject().getId(),
                q.getSubject().getName(),
                q.getChapter() != null ? q.getChapter().getId() : null,
                q.getChapter() != null ? q.getChapter().getName() : null,
                q.getMaterial() != null ? q.getMaterial().getId() : null,
                q.getContent(),
                q.getExplanation(),
                q.getDifficulty(),
                q.getSource(),
                q.getStatus(),
                q.getOptions().stream().map(QuestionOptionResponse::from).toList(),
                q.getCreatedAt(),
                q.getUpdatedAt()
        );
    }
}
