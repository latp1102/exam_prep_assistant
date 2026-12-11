package com.examprep.dto.response;

import com.examprep.entity.Material;
import java.time.LocalDateTime;

public record MaterialResponse(
        Long id,
        Long subjectId,
        String subjectName,
        Long chapterId,
        String chapterName,
        String originalFilename,
        String fileType,
        long fileSize,
        Material.Status status,
        String errorMessage,
        Integer extractedCharCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static MaterialResponse from(Material m) {
        return new MaterialResponse(
                m.getId(),
                m.getSubject().getId(),
                m.getSubject().getName(),
                m.getChapter() != null ? m.getChapter().getId() : null,
                m.getChapter() != null ? m.getChapter().getName() : null,
                m.getOriginalFilename(),
                m.getFileType(),
                m.getFileSize(),
                m.getStatus(),
                m.getErrorMessage(),
                m.getExtractedText() != null ? m.getExtractedText().length() : 0,
                m.getCreatedAt(),
                m.getUpdatedAt()
        );
    }
}
