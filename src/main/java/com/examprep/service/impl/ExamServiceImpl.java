package com.examprep.service.impl;

import com.examprep.dto.request.CreateExamRequest;
import com.examprep.dto.request.SaveExamAnswerRequest;
import com.examprep.dto.response.ExamResponse;
import com.examprep.dto.response.ExamSummaryResponse;
import com.examprep.dto.response.PageResponse;
import com.examprep.entity.*;
import com.examprep.exception.BadRequestException;
import com.examprep.exception.BusinessException;
import com.examprep.exception.ResourceNotFoundException;
import com.examprep.repository.*;
import com.examprep.service.ExamService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.List;

@Service
public class ExamServiceImpl implements ExamService {

    private final ExamRepository examRepository;
    private final ExamQuestionRepository examQuestionRepository;
    private final SubjectRepository subjectRepository;
    private final ChapterRepository chapterRepository;
    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository questionOptionRepository;
    private final UserRepository userRepository;

    public ExamServiceImpl(ExamRepository examRepository,
                           ExamQuestionRepository examQuestionRepository,
                           SubjectRepository subjectRepository,
                           ChapterRepository chapterRepository,
                           QuestionRepository questionRepository,
                           QuestionOptionRepository questionOptionRepository,
                           UserRepository userRepository) {
        this.examRepository = examRepository;
        this.examQuestionRepository = examQuestionRepository;
        this.subjectRepository = subjectRepository;
        this.chapterRepository = chapterRepository;
        this.questionRepository = questionRepository;
        this.questionOptionRepository = questionOptionRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public ExamResponse createExam(Long userId, CreateExamRequest request) {
        Subject subject = subjectRepository.findByIdAndUserId(request.subjectId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy môn học"));

        if (request.chapterId() != null) {
            Chapter chapter = chapterRepository.findByIdAndSubjectUserId(request.chapterId(), userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chương học"));
            if (!chapter.getSubject().getId().equals(subject.getId())) {
                throw new BadRequestException("Chương học không thuộc môn học đã chọn");
            }
        }

        List<Question> candidates = questionRepository.findCandidatesForExam(
                userId, subject.getId(), request.chapterId(), request.difficulty());

        if (candidates.size() < request.questionCount()) {
            throw new BusinessException(HttpStatus.UNPROCESSABLE_ENTITY, "NOT_ENOUGH_QUESTIONS",
                    String.format("Không đủ câu hỏi phù hợp (hiện có %d, yêu cầu %d)",
                            candidates.size(), request.questionCount()));
        }

        Collections.shuffle(candidates);
        List<Question> selected = candidates.subList(0, request.questionCount());

        String title = (request.title() != null && !request.title().isBlank())
                ? request.title().trim()
                : "Luyện tập " + subject.getName();

        Exam exam = new Exam();
        exam.setUser(userRepository.getReferenceById(userId));
        exam.setSubject(subject);
        exam.setTitle(title);
        exam.setDifficulty(request.difficulty());
        exam.setTotalQuestions(selected.size());
        exam.setDurationMinutes(request.durationMinutes());
        exam.setStatus(Exam.Status.IN_PROGRESS);
        exam.setStartedAt(LocalDateTime.now(ZoneOffset.UTC));

        for (int i = 0; i < selected.size(); i++) {
            ExamQuestion eq = new ExamQuestion();
            eq.setExam(exam);
            eq.setQuestion(selected.get(i));
            eq.setQuestionOrder(i + 1);
            eq.setFlagged(false);
            exam.getExamQuestions().add(eq);
        }

        Exam saved = examRepository.saveAndFlush(exam);
        return toExamResponse(saved);
    }

    @Override
    @Transactional
    public ExamResponse getExam(Long userId, Long examId) {
        Exam exam = examRepository.findByIdAndUserId(examId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài thi"));

        if (exam.getStatus() == Exam.Status.IN_PROGRESS && isExpired(exam)) {
            gradeAndFinalize(exam, userId, Exam.Status.EXPIRED);
            exam = examRepository.findByIdAndUserId(examId, userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài thi"));
        }

        return toExamResponse(exam);
    }

    @Override
    @Transactional
    public ExamResponse saveAnswer(Long userId, Long examId, SaveExamAnswerRequest request) {
        Exam exam = examRepository.findByIdAndUserId(examId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài thi"));

        if (exam.getStatus() != Exam.Status.IN_PROGRESS) {
            throw new BusinessException(HttpStatus.CONFLICT, "EXAM_ALREADY_SUBMITTED",
                    "Bài thi đã kết thúc, không thể thay đổi đáp án");
        }
        if (isExpired(exam)) {
            gradeAndFinalize(exam, userId, Exam.Status.EXPIRED);
            throw new BusinessException(HttpStatus.CONFLICT, "EXAM_EXPIRED",
                    "Bài thi đã hết thời gian làm bài và đã được tự động nộp");
        }

        ExamQuestion eq = examQuestionRepository.findByExamIdAndQuestionId(examId, request.questionId())
                .orElseThrow(() -> new ResourceNotFoundException("Câu hỏi không thuộc bài thi này"));

        if (request.selectedOptionId() != null) {
            QuestionOption option = questionOptionRepository.findById(request.selectedOptionId())
                    .orElseThrow(() -> new BadRequestException("Phương án lựa chọn không tồn tại"));
            if (!option.getQuestion().getId().equals(eq.getQuestion().getId())) {
                throw new BadRequestException("Phương án lựa chọn không thuộc câu hỏi tương ứng");
            }
            eq.setSelectedOption(option);
        }

        if (request.flagged() != null) {
            eq.setFlagged(request.flagged());
        }

        examQuestionRepository.save(eq);
        return toExamResponse(exam);
    }

    @Override
    @Transactional
    public ExamResponse submitExam(Long userId, Long examId) {
        Exam exam = examRepository.findByIdAndUserId(examId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài thi"));

        if (exam.getStatus() != Exam.Status.IN_PROGRESS) {
            return toExamResponse(exam);
        }

        Exam.Status targetStatus = isExpired(exam) ? Exam.Status.EXPIRED : Exam.Status.SUBMITTED;
        gradeAndFinalize(exam, userId, targetStatus);

        Exam refreshed = examRepository.findByIdAndUserId(examId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài thi"));
        return toExamResponse(refreshed);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ExamSummaryResponse> getHistory(Long userId, Long subjectId, Pageable pageable) {
        Page<Exam> page = (subjectId != null)
                ? examRepository.findByUserIdAndSubjectIdOrderByStartedAtDesc(userId, subjectId, pageable)
                : examRepository.findByUserIdOrderByStartedAtDesc(userId, pageable);
        return PageResponse.from(page.map(ExamSummaryResponse::from));
    }

    private void gradeAndFinalize(Exam exam, Long userId, Exam.Status targetStatus) {
        List<ExamQuestion> examQuestions = examQuestionRepository.findByExamIdOrderByQuestionOrderAsc(exam.getId());
        int correct = 0;
        int total = examQuestions.size();

        for (ExamQuestion eq : examQuestions) {
            boolean isRight = eq.getSelectedOption() != null && eq.getSelectedOption().isCorrect();
            eq.setIsCorrect(isRight);
            if (isRight) {
                correct++;
            }
        }
        int wrong = total - correct;
        BigDecimal score = total == 0
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(correct)
                        .multiply(BigDecimal.TEN)
                        .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        int affected = examRepository.submitIfInProgress(
                exam.getId(), userId, targetStatus, score, correct, wrong, now);
        if (affected > 0) {
            examQuestionRepository.saveAll(examQuestions);
        }
    }

    private boolean isExpired(Exam exam) {
        LocalDateTime deadline = exam.getStartedAt().plusMinutes(exam.getDurationMinutes());
        return LocalDateTime.now(ZoneOffset.UTC).isAfter(deadline);
    }

    private ExamResponse toExamResponse(Exam exam) {
        boolean finished = exam.getStatus() != Exam.Status.IN_PROGRESS;
        long remainingSeconds = 0;
        if (!finished) {
            LocalDateTime deadline = exam.getStartedAt().plusMinutes(exam.getDurationMinutes());
            remainingSeconds = Math.max(0, Duration.between(LocalDateTime.now(ZoneOffset.UTC), deadline).getSeconds());
        }

        List<ExamQuestion> eqList = examQuestionRepository.findByExamIdOrderByQuestionOrderAsc(exam.getId());
        List<ExamResponse.ExamQuestionItemResponse> questionItems = eqList.stream()
                .map(eq -> {
                    Question q = eq.getQuestion();
                    List<ExamResponse.ExamOptionResponse> options = q.getOptions().stream()
                            .map(opt -> new ExamResponse.ExamOptionResponse(
                                    opt.getId(),
                                    opt.getContent(),
                                    opt.getOptionOrder(),
                                    finished ? opt.isCorrect() : null
                            ))
                            .toList();

                    return new ExamResponse.ExamQuestionItemResponse(
                            q.getId(),
                            eq.getQuestionOrder(),
                            q.getContent(),
                            q.getDifficulty(),
                            q.getChapter() != null ? q.getChapter().getId() : null,
                            q.getChapter() != null ? q.getChapter().getName() : null,
                            eq.getSelectedOption() != null ? eq.getSelectedOption().getId() : null,
                            eq.isFlagged(),
                            finished ? eq.getIsCorrect() : null,
                            finished ? q.getExplanation() : null,
                            options
                    );
                })
                .toList();

        return new ExamResponse(
                exam.getId(),
                exam.getSubject().getId(),
                exam.getSubject().getName(),
                exam.getTitle(),
                exam.getDifficulty(),
                exam.getTotalQuestions(),
                exam.getDurationMinutes(),
                remainingSeconds,
                exam.getStatus(),
                exam.getScore(),
                exam.getCorrectCount(),
                exam.getWrongCount(),
                exam.getStartedAt(),
                exam.getSubmittedAt(),
                questionItems
        );
    }
}
