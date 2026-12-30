package com.examprep.dto.response;

import com.examprep.entity.Lesson;
import java.time.LocalDateTime;

public record LessonResponse(
        Long id,
        Long chapterId,
        String name,
        String learningObjective,
        String videoUrl,
        String content,
        int orderIndex,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static LessonResponse from(Lesson lesson) {
        return new LessonResponse(
                lesson.getId(),
                lesson.getChapter().getId(),
                lesson.getName(),
                lesson.getLearningObjective(),
                lesson.getVideoUrl(),
                lesson.getContent(),
                lesson.getOrderIndex(),
                lesson.getCreatedAt(),
                lesson.getUpdatedAt()
        );
    }
}
