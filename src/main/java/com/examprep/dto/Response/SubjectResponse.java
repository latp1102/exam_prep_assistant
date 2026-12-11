package com.examprep.dto.response;

import com.examprep.entity.Subject;
import java.time.LocalDateTime;
import java.util.List;

public record SubjectResponse(
        Long id,
        String name,
        String description,
        long chapterCount,
        long materialCount,
        List<ChapterResponse> chapters,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static SubjectResponse summary(Subject subject, long chapterCount, long materialCount) {
        return new SubjectResponse(
                subject.getId(),
                subject.getName(),
                subject.getDescription(),
                chapterCount,
                materialCount,
                null,
                subject.getCreatedAt(),
                subject.getUpdatedAt()
        );
    }
}
