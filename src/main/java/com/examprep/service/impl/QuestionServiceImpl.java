package com.examprep.service.impl;

import com.examprep.dto.request.QuestionRequest;
import com.examprep.dto.response.PageResponse;
import com.examprep.dto.response.QuestionResponse;
import com.examprep.entity.*;
import com.examprep.exception.BadRequestException;
import com.examprep.exception.ResourceNotFoundException;
import com.examprep.repository.*;
import com.examprep.service.QuestionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class QuestionServiceImpl implements QuestionService {

    private final QuestionRepository questionRepository;
    private final SubjectRepository subjectRepository;
    private final ChapterRepository chapterRepository;
    private final MaterialRepository materialRepository;
    private final ExamQuestionRepository examQuestionRepository;
    private final UserRepository userRepository;

    public QuestionServiceImpl(QuestionRepository questionRepository,
                               SubjectRepository subjectRepository,
                               ChapterRepository chapterRepository,
                               MaterialRepository materialRepository,
                               ExamQuestionRepository examQuestionRepository,
                               UserRepository userRepository) {
        this.questionRepository = questionRepository;
        this.subjectRepository = subjectRepository;
        this.chapterRepository = chapterRepository;
        this.materialRepository = materialRepository;
        this.examQuestionRepository = examQuestionRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<QuestionResponse> list(Long userId, Long subjectId, Long chapterId,
                                               Question.Difficulty difficulty, String keyword, Pageable pageable) {
        String q = keyword == null ? null : keyword.trim();
        Page<QuestionResponse> page = questionRepository
                .searchActiveQuestions(userId, subjectId, chapterId, difficulty, q, pageable)
                .map(QuestionResponse::from);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public QuestionResponse getDetail(Long userId, Long questionId) {
        Question question = questionRepository.findByIdAndUserIdAndStatus(questionId, userId, Question.Status.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy câu hỏi"));
        return QuestionResponse.from(question);
    }

    @Override
    @Transactional
    public QuestionResponse create(Long userId, QuestionRequest request) {
        validateOptions(request.options());

        Subject subject = subjectRepository.findByIdAndUserId(request.subjectId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy môn học"));
        Chapter chapter = resolveChapter(userId, subject.getId(), request.chapterId());
        Material material = resolveMaterial(userId, subject.getId(), request.materialId());

        Question question = new Question();
        question.setUser(userRepository.getReferenceById(userId));
        question.setSubject(subject);
        question.setChapter(chapter);
        question.setMaterial(material);
        question.setContent(request.content().trim());
        question.setExplanation(request.explanation() != null ? request.explanation().trim() : null);
        question.setDifficulty(request.difficulty());
        question.setSource(Question.Source.MANUAL);
        question.setStatus(Question.Status.ACTIVE);
        question.replaceOptions(buildOptions(request.options()));

        return QuestionResponse.from(questionRepository.save(question));
    }

    @Override
    @Transactional
    public QuestionResponse update(Long userId, Long questionId, QuestionRequest request) {
        validateOptions(request.options());

        Question question = questionRepository.findByIdAndUserIdAndStatus(questionId, userId, Question.Status.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy câu hỏi"));

        Subject subject = subjectRepository.findByIdAndUserId(request.subjectId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy môn học"));
        Chapter chapter = resolveChapter(userId, subject.getId(), request.chapterId());
        Material material = resolveMaterial(userId, subject.getId(), request.materialId());

        question.setSubject(subject);
        question.setChapter(chapter);
        question.setMaterial(material);
        question.setContent(request.content().trim());
        question.setExplanation(request.explanation() != null ? request.explanation().trim() : null);
        question.setDifficulty(request.difficulty());
        question.replaceOptions(buildOptions(request.options()));

        return QuestionResponse.from(questionRepository.save(question));
    }

    @Override
    @Transactional
    public void delete(Long userId, Long questionId) {
        Question question = questionRepository.findByIdAndUserIdAndStatus(questionId, userId, Question.Status.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy câu hỏi"));

        if (examQuestionRepository.existsByQuestionId(questionId)) {
            question.setStatus(Question.Status.DELETED);
            questionRepository.save(question);
        } else {
            questionRepository.delete(question);
        }
    }

    public static void validateOptions(List<QuestionRequest.QuestionOptionRequest> options) {
        if (options == null || options.size() < 2 || options.size() > 6) {
            throw new BadRequestException("Mỗi câu hỏi phải có từ 2 đến 6 phương án");
        }
        long correctCount = options.stream().filter(QuestionRequest.QuestionOptionRequest::isCorrect).count();
        if (correctCount != 1) {
            throw new BadRequestException("Mỗi câu hỏi phải có đúng 1 đáp án đúng");
        }
    }

    public static List<QuestionOption> buildOptions(List<QuestionRequest.QuestionOptionRequest> optionRequests) {
        List<QuestionOption> list = new ArrayList<>();
        for (int i = 0; i < optionRequests.size(); i++) {
            QuestionRequest.QuestionOptionRequest req = optionRequests.get(i);
            QuestionOption opt = new QuestionOption();
            opt.setContent(req.content().trim());
            opt.setCorrect(req.isCorrect());
            opt.setOptionOrder(i + 1);
            list.add(opt);
        }
        return list;
    }

    private Chapter resolveChapter(Long userId, Long subjectId, Long chapterId) {
        if (chapterId == null) return null;
        Chapter chapter = chapterRepository.findByIdAndSubjectUserId(chapterId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chương học"));
        if (!chapter.getSubject().getId().equals(subjectId)) {
            throw new BadRequestException("Chương học không thuộc môn học đã chọn");
        }
        return chapter;
    }

    private Material resolveMaterial(Long userId, Long subjectId, Long materialId) {
        if (materialId == null) return null;
        Material material = materialRepository.findByIdAndUserId(materialId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài liệu"));
        if (!material.getSubject().getId().equals(subjectId)) {
            throw new BadRequestException("Tài liệu không thuộc môn học đã chọn");
        }
        return material;
    }
}
