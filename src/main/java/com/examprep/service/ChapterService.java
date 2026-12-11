package com.examprep.service;

import com.examprep.dto.request.ChapterRequest;
import com.examprep.dto.response.ChapterResponse;

import java.util.List;

public interface ChapterService {
    List<ChapterResponse> listBySubject(Long userId, Long subjectId);
    ChapterResponse create(Long userId, ChapterRequest request);
    ChapterResponse update(Long userId, Long chapterId, ChapterRequest request);
    void delete(Long userId, Long chapterId);
}
