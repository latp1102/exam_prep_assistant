package com.examprep.dto.response;

import com.examprep.entity.Chapter;
import java.time.LocalDateTime;

public record ChapterResponse(
        Long id,
        Long subjectId,
        String name,
        String description,
        int orderIndex,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ChapterResponse from(Chapter chapter) {
        return new ChapterResponse(
                chapter.getId(),
                chapter.getSubject().getId(),
                chapter.getName(),
                chapter.getDescription(),
                chapter.getOrderIndex(),
                chapter.getCreatedAt(),
                chapter.getUpdatedAt()
        );
    }
}
