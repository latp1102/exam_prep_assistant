package com.examprep.service.impl;

import com.examprep.dto.response.LessonResponse;
import com.examprep.dto.request.LessonRequest;
import com.examprep.entity.Chapter;
import com.examprep.entity.Lesson;
import com.examprep.exception.ResourceAlreadyExistsException;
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

    @Override
    @Transactional
    public LessonResponse create(Long userId, LessonRequest request) {
        Chapter chapter = chapterRepository.findByIdAndSubjectUserId(request.chapterId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chương học"));
        String name = request.name().trim();
        if (lessonRepository.existsByChapterIdAndNameIgnoreCase(chapter.getId(), name)) {
            throw new ResourceAlreadyExistsException("LESSON_ALREADY_EXISTS",
                    "Tên bài học đã tồn tại trong chương");
        }

        Lesson lesson = new Lesson();
        lesson.setChapter(chapter);
        lesson.setName(name);
        lesson.setLearningObjective(request.learningObjective().trim());
        lesson.setVideoUrl(normalizeOptionalText(request.videoUrl()));
        lesson.setContent(normalizeOptionalText(request.content()));
        lesson.setOrderIndex(request.orderIndex() == null ? 0 : request.orderIndex());
        return LessonResponse.from(lessonRepository.save(lesson));
    }

    @Override
    @Transactional
    public LessonResponse update(Long userId, Long lessonId, LessonRequest request) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài học"));
        chapterRepository.findByIdAndSubjectUserId(lesson.getChapter().getId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài học"));
        Chapter chapter = chapterRepository.findByIdAndSubjectUserId(request.chapterId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chương học"));
        String name = request.name().trim();
        if (lessonRepository.existsByChapterIdAndNameIgnoreCaseAndIdNot(chapter.getId(), name, lessonId)) {
            throw new ResourceAlreadyExistsException("LESSON_ALREADY_EXISTS",
                    "Tên bài học đã tồn tại trong chương");
        }

        lesson.setChapter(chapter);
        lesson.setName(name);
        lesson.setLearningObjective(request.learningObjective().trim());
        lesson.setVideoUrl(normalizeOptionalText(request.videoUrl()));
        lesson.setContent(normalizeOptionalText(request.content()));
        lesson.setOrderIndex(request.orderIndex() == null ? lesson.getOrderIndex() : request.orderIndex());
        return LessonResponse.from(lessonRepository.save(lesson));
    }

    @Override
    @Transactional
    public void delete(Long userId, Long lessonId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài học"));
        chapterRepository.findByIdAndSubjectUserId(lesson.getChapter().getId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài học"));
        lessonRepository.delete(lesson);
    }

    private String normalizeOptionalText(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
