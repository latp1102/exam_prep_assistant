package com.examprep.service.impl;

import com.examprep.dto.request.ChapterRequest;
import com.examprep.dto.response.ChapterResponse;
import com.examprep.entity.Chapter;
import com.examprep.entity.Subject;
import com.examprep.exception.ResourceAlreadyExistsException;
import com.examprep.exception.ResourceNotFoundException;
import com.examprep.repository.ChapterRepository;
import com.examprep.repository.SubjectRepository;
import com.examprep.service.ChapterService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ChapterServiceImpl implements ChapterService {

    private final ChapterRepository chapterRepository;
    private final SubjectRepository subjectRepository;

    public ChapterServiceImpl(ChapterRepository chapterRepository, SubjectRepository subjectRepository) {
        this.chapterRepository = chapterRepository;
        this.subjectRepository = subjectRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChapterResponse> listBySubject(Long userId, Long subjectId) {
        subjectRepository.findByIdAndUserId(subjectId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy môn học"));
        return chapterRepository.findBySubjectIdOrderByOrderIndexAscIdAsc(subjectId)
                .stream()
                .map(ChapterResponse::from)
                .toList();
    }

    @Override
    @Transactional
    public ChapterResponse create(Long userId, ChapterRequest request) {
        Subject subject = subjectRepository.findByIdAndUserId(request.subjectId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy môn học"));

        String name = request.name().trim();
        if (chapterRepository.existsBySubjectIdAndNameIgnoreCase(subject.getId(), name)) {
            throw new ResourceAlreadyExistsException("Chương với tên này đã tồn tại trong môn học");
        }

        Chapter chapter = new Chapter();
        chapter.setSubject(subject);
        chapter.setName(name);
        chapter.setDescription(request.description() != null ? request.description().trim() : null);
        chapter.setOrderIndex(request.orderIndex() != null ? request.orderIndex() : 0);

        return ChapterResponse.from(chapterRepository.save(chapter));
    }

    @Override
    @Transactional
    public ChapterResponse update(Long userId, Long chapterId, ChapterRequest request) {
        Chapter chapter = chapterRepository.findByIdAndSubjectUserId(chapterId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chương học"));

        String name = request.name().trim();
        if (chapterRepository.existsBySubjectIdAndNameIgnoreCaseAndIdNot(
                chapter.getSubject().getId(), name, chapterId)) {
            throw new ResourceAlreadyExistsException("Chương với tên này đã tồn tại trong môn học");
        }

        chapter.setName(name);
        chapter.setDescription(request.description() != null ? request.description().trim() : null);
        if (request.orderIndex() != null) {
            chapter.setOrderIndex(request.orderIndex());
        }

        return ChapterResponse.from(chapterRepository.save(chapter));
    }

    @Override
    @Transactional
    public void delete(Long userId, Long chapterId) {
        Chapter chapter = chapterRepository.findByIdAndSubjectUserId(chapterId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chương học"));
        chapterRepository.delete(chapter);
    }
}
