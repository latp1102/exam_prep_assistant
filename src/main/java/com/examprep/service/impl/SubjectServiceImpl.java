package com.examprep.service.impl;

import com.examprep.dto.request.SubjectRequest;
import com.examprep.dto.response.ChapterResponse;
import com.examprep.dto.response.PageResponse;
import com.examprep.dto.response.SubjectResponse;
import com.examprep.entity.Subject;
import com.examprep.entity.User;
import com.examprep.exception.ResourceAlreadyExistsException;
import com.examprep.exception.ResourceNotFoundException;
import com.examprep.repository.ChapterRepository;
import com.examprep.repository.MaterialRepository;
import com.examprep.repository.SubjectRepository;
import com.examprep.repository.UserRepository;
import com.examprep.service.SubjectService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SubjectServiceImpl implements SubjectService {

    private final SubjectRepository subjectRepository;
    private final ChapterRepository chapterRepository;
    private final MaterialRepository materialRepository;
    private final UserRepository userRepository;

    public SubjectServiceImpl(SubjectRepository subjectRepository,
                              ChapterRepository chapterRepository,
                              MaterialRepository materialRepository,
                              UserRepository userRepository) {
        this.subjectRepository = subjectRepository;
        this.chapterRepository = chapterRepository;
        this.materialRepository = materialRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<SubjectResponse> list(Long userId, String keyword, Pageable pageable) {
        String q = keyword == null ? null : keyword.trim();
        Page<SubjectResponse> page = subjectRepository.searchByUserId(userId, q, pageable)
                .map(s -> SubjectResponse.summary(
                        s,
                        chapterRepository.countBySubjectId(s.getId()),
                        materialRepository.countBySubjectId(s.getId())
                ));
        return PageResponse.from(page);
    }

    @Override
    @Transactional
    public SubjectResponse create(Long userId, SubjectRequest request) {
        String name = request.name().trim();
        if (subjectRepository.existsByUserIdAndNameIgnoreCase(userId, name)) {
            throw new ResourceAlreadyExistsException("Môn học với tên này đã tồn tại");
        }

        User user = userRepository.getReferenceById(userId);
        Subject subject = new Subject();
        subject.setUser(user);
        subject.setName(name);
        subject.setDescription(request.description() != null ? request.description().trim() : null);

        Subject saved = subjectRepository.save(subject);
        return SubjectResponse.summary(saved, 0L, 0L);
    }

    @Override
    @Transactional(readOnly = true)
    public SubjectResponse getDetail(Long userId, Long subjectId) {
        Subject subject = subjectRepository.findByIdAndUserId(subjectId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy môn học"));
        List<ChapterResponse> chapters = chapterRepository.findBySubjectIdOrderByOrderIndexAscIdAsc(subjectId)
                .stream()
                .map(ChapterResponse::from)
                .toList();
        long materialCount = materialRepository.countBySubjectId(subjectId);

        return new SubjectResponse(
                subject.getId(),
                subject.getName(),
                subject.getDescription(),
                chapters.size(),
                materialCount,
                chapters,
                subject.getCreatedAt(),
                subject.getUpdatedAt()
        );
    }

    @Override
    @Transactional
    public SubjectResponse update(Long userId, Long subjectId, SubjectRequest request) {
        Subject subject = subjectRepository.findByIdAndUserId(subjectId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy môn học"));

        String name = request.name().trim();
        if (subjectRepository.existsByUserIdAndNameIgnoreCaseAndIdNot(userId, name, subjectId)) {
            throw new ResourceAlreadyExistsException("Môn học với tên này đã tồn tại");
        }

        subject.setName(name);
        subject.setDescription(request.description() != null ? request.description().trim() : null);
        Subject saved = subjectRepository.save(subject);
        return SubjectResponse.summary(
                saved,
                chapterRepository.countBySubjectId(subjectId),
                materialRepository.countBySubjectId(subjectId)
        );
    }

    @Override
    @Transactional
    public void delete(Long userId, Long subjectId) {
        Subject subject = subjectRepository.findByIdAndUserId(subjectId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy môn học"));
        subjectRepository.delete(subject);
    }
}
