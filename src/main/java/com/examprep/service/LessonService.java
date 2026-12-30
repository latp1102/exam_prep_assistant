package com.examprep.service;

import com.examprep.dto.response.LessonResponse;
import com.examprep.dto.request.LessonRequest;

import java.util.List;

public interface LessonService {
    List<LessonResponse> listByChapter(Long userId, Long chapterId);
    LessonResponse create(Long userId, LessonRequest request);
    LessonResponse update(Long userId, Long lessonId, LessonRequest request);
    void delete(Long userId, Long lessonId);
}
