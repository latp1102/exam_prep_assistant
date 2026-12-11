package com.examprep.service.impl;

import com.examprep.dto.response.LessonResponse;
import com.examprep.exception.ResourceNotFoundException;
import com.examprep.repository.ChapterRepository;
import com.examprep.repository.LessonRepository;
import com.examprep.service.LessonService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LessonServiceImpl implements LessonService {

    private final ChapterRepository chapterRepository;
    private final LessonRepository lessonRepository;

    public LessonServiceImpl(ChapterRepository chapterRepository, LessonRepository lessonRepository) {
        this.chapterRepository = chapterRepository;
        this.lessonRepository = lessonRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<LessonResponse> listByChapter(Long userId, Long chapterId) {
        chapterRepository.findByIdAndSubjectUserId(chapterId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chương học"));
        return lessonRepository.findByChapterIdOrderByOrderIndexAscIdAsc(chapterId)
                .stream()
                .map(LessonResponse::from)
                .toList();
    }
}
