package com.examprep.service.impl;

import com.examprep.dto.request.AiApproveQuestionsRequest;
import com.examprep.dto.request.AiExplainRequest;
import com.examprep.dto.request.AiGenerateQuestionsRequest;
import com.examprep.dto.response.AiApproveResponse;
import com.examprep.dto.response.AiExplainResponse;
import com.examprep.dto.response.AiGeneratePreviewResponse;
import com.examprep.entity.*;
import com.examprep.exception.BadRequestException;
import com.examprep.exception.BusinessException;
import com.examprep.exception.ResourceNotFoundException;
import com.examprep.integration.ai.AiGateway;
import com.examprep.integration.ai.AiPromptBuilder;
import com.examprep.integration.ai.AiRawResponse;
import com.examprep.integration.ai.AiResponseValidator;
import com.examprep.repository.*;
import com.examprep.service.AiService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class AiServiceImpl implements AiService {

    private final MaterialRepository materialRepository;
    private final SubjectRepository subjectRepository;
    private final ChapterRepository chapterRepository;
    private final QuestionRepository questionRepository;
    private final UserRepository userRepository;
    private final AiGateway aiGateway;
    private final AiPromptBuilder promptBuilder;
    private final AiResponseValidator responseValidator;

    public AiServiceImpl(MaterialRepository materialRepository,
                         SubjectRepository subjectRepository,
                         ChapterRepository chapterRepository,
                         QuestionRepository questionRepository,
                         UserRepository userRepository,
                         AiGateway aiGateway,
                         AiPromptBuilder promptBuilder,
                         AiResponseValidator responseValidator) {
        this.materialRepository = materialRepository;
        this.subjectRepository = subjectRepository;
        this.chapterRepository = chapterRepository;
        this.questionRepository = questionRepository;
        this.userRepository = userRepository;
        this.aiGateway = aiGateway;
        this.promptBuilder = promptBuilder;
        this.responseValidator = responseValidator;
    }

    @Override
    @Transactional(readOnly = true)
    public AiGeneratePreviewResponse generatePreview(Long userId, AiGenerateQuestionsRequest request) {
        Material material = materialRepository.findByIdAndUserId(request.materialId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài liệu"));

        if (!material.getSubject().getId().equals(request.subjectId())) {
            throw new BadRequestException("Tài liệu không thuộc môn học đã chọn");
        }
        if (material.getStatus() != Material.Status.READY || material.getExtractedText() == null) {
            throw new BusinessException(HttpStatus.CONFLICT, "MATERIAL_NOT_READY",
                    "Tài liệu chưa trích xuất văn bản thành công, không thể sinh câu hỏi");
        }
        if (request.chapterId() != null) {
            Chapter chapter = chapterRepository.findByIdAndSubjectUserId(request.chapterId(), userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chương học"));
            if (!chapter.getSubject().getId().equals(request.subjectId())) {
                throw new BadRequestException("Chương học không thuộc môn học đã chọn");
            }
        }

        String difficulty = request.difficulty() != null ? request.difficulty() : "MIXED";
        String systemPrompt = promptBuilder.buildGenerateSystemPrompt();
        String userPrompt = promptBuilder.buildGenerateUserPrompt(
                material.getExtractedText(), request.questionCount(), difficulty);

        User user = userRepository.getReferenceById(userId);
        AiRawResponse raw = aiGateway.executeWithRetryAndLog(
                user, AICallLog.CallType.GENERATE_QUESTIONS, systemPrompt, userPrompt);

        AiResponseValidator.ValidatedPreview validated = responseValidator
                .parseAndValidateQuestions(raw.content(), request.questionCount());

        return new AiGeneratePreviewResponse(
                request.subjectId(),
                request.materialId(),
                request.chapterId(),
                validated.questions(),
                validated.questions().size(),
                validated.warnings(),
                "Câu hỏi chỉ ở chế độ xem trước (chưa lưu DB). Vui lòng kiểm tra và bấm Duyệt để lưu."
        );
    }

    @Override
    @Transactional
    public AiApproveResponse approveAndSave(Long userId, AiApproveQuestionsRequest request) {
        Subject subject = subjectRepository.findByIdAndUserId(request.subjectId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy môn học"));
        Material material = materialRepository.findByIdAndUserId(request.materialId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài liệu"));
        if (!material.getSubject().getId().equals(subject.getId())) {
            throw new BadRequestException("Tài liệu không thuộc môn học đã chọn");
        }

        Chapter chapter = null;
        if (request.chapterId() != null) {
            chapter = chapterRepository.findByIdAndSubjectUserId(request.chapterId(), userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chương học"));
            if (!chapter.getSubject().getId().equals(subject.getId())) {
                throw new BadRequestException("Chương học không thuộc môn học đã chọn");
            }
        }

        User user = userRepository.getReferenceById(userId);
        List<Long> savedIds = new ArrayList<>();

        for (AiApproveQuestionsRequest.ApprovedQuestionItem item : request.questions()) {
            QuestionServiceImpl.validateOptions(item.options());

            Question q = new Question();
            q.setUser(user);
            q.setSubject(subject);
            q.setChapter(chapter);
            q.setMaterial(material);
            q.setContent(item.content().trim());
            q.setExplanation(item.explanation() != null ? item.explanation().trim() : null);
            q.setDifficulty(item.difficulty());
            q.setSource(Question.Source.AI);
            q.setStatus(Question.Status.ACTIVE);
            q.replaceOptions(QuestionServiceImpl.buildOptions(item.options()));

            Question saved = questionRepository.save(q);
            savedIds.add(saved.getId());
        }

        return new AiApproveResponse(savedIds.size(), savedIds);
    }

    @Override
    @Transactional(readOnly = true)
    public AiExplainResponse explainAnswer(Long userId, AiExplainRequest request) {
        String context = request.context();
        if ((context == null || context.isBlank()) && request.questionId() != null) {
            Question q = questionRepository.findByIdAndUserId(request.questionId(), userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy câu hỏi"));
            if (q.getMaterial() != null && q.getMaterial().getExtractedText() != null) {
                String txt = q.getMaterial().getExtractedText();
                context = txt.length() > 3000 ? txt.substring(0, 3000) : txt;
            } else if (q.getExplanation() != null) {
                context = q.getExplanation();
            }
        }

        boolean hasContext = context != null && !context.isBlank();
        AiExplainRequest enriched = new AiExplainRequest(
                request.questionId(),
                request.questionContent(),
                request.options(),
                request.correctAnswer(),
                request.selectedAnswer(),
                context
        );

        String systemPrompt = promptBuilder.buildExplainSystemPrompt();
        String userPrompt = promptBuilder.buildExplainUserPrompt(enriched);
        User user = userRepository.getReferenceById(userId);

        AiRawResponse raw = aiGateway.executeWithRetryAndLog(
                user, AICallLog.CallType.EXPLAIN_ANSWER, systemPrompt, userPrompt);

        return responseValidator.parseAndValidateExplanation(raw.content(), hasContext);
    }
}
