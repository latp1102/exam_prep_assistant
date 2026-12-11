package com.examprep.service;

import com.examprep.dto.response.LessonResponse;

import java.util.List;

public interface LessonService {
    List<LessonResponse> listByChapter(Long userId, Long chapterId);
}
