package com.examprep.service.impl;

import com.examprep.dto.response.DashboardResponse;
import com.examprep.dto.response.SubjectAnalyticsResponse;
import com.examprep.entity.*;
import com.examprep.exception.ResourceNotFoundException;
import com.examprep.repository.*;
import com.examprep.service.AnalyticsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class AnalyticsServiceImpl implements AnalyticsService {

    private static final double WEAK_ACCURACY_THRESHOLD = 60.0;
    private static final int MIN_SAMPLE_SIZE = 2;

    private final SubjectRepository subjectRepository;
    private final MaterialRepository materialRepository;
    private final QuestionRepository questionRepository;
    private final ExamRepository examRepository;
    private final ExamQuestionRepository examQuestionRepository;

    public AnalyticsServiceImpl(SubjectRepository subjectRepository,
                                MaterialRepository materialRepository,
                                QuestionRepository questionRepository,
                                ExamRepository examRepository,
                                ExamQuestionRepository examQuestionRepository) {
        this.subjectRepository = subjectRepository;
        this.materialRepository = materialRepository;
        this.questionRepository = questionRepository;
        this.examRepository = examRepository;
        this.examQuestionRepository = examQuestionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(Long userId) {
        long totalSubjects = subjectRepository.countByUserId(userId);
        long totalMaterials = materialRepository.countByUserId(userId);
        long totalQuestions = questionRepository.countByUserIdAndStatus(userId, Question.Status.ACTIVE);
        long totalExams = examRepository.countByUserId(userId);

        List<Exam.Status> completedStatuses = List.of(Exam.Status.SUBMITTED, Exam.Status.EXPIRED);
        List<Exam> completedExamsList = examRepository.findByUserIdAndStatusInOrderBySubmittedAtAsc(userId, completedStatuses);
        long completedExams = completedExamsList.size();

        BigDecimal avgScore = calculateAverageScore(completedExamsList);
        double completionRate = totalExams == 0 ? 0.0 : roundTwo((completedExams * 100.0) / totalExams);

        List<DashboardResponse.ProgressPoint> progress = completedExamsList.stream()
                .map(e -> new DashboardResponse.ProgressPoint(
                        e.getId(),
                        e.getTitle(),
                        e.getSubject().getName(),
                        e.getScore() != null ? e.getScore() : BigDecimal.ZERO,
                        e.getSubmittedAt()
                ))
                .toList();

        List<ExamQuestion> answered = examQuestionRepository.findCompletedByUserId(userId);
        List<DashboardResponse.WeakTopicItem> weakTopics = computeWeakTopics(answered);
        List<DashboardResponse.StudyRecommendation> recommendations = buildRecommendations(weakTopics);

        return new DashboardResponse(
                totalSubjects,
                totalMaterials,
                totalQuestions,
                totalExams,
                completedExams,
                avgScore,
                completionRate,
                progress,
                weakTopics,
                recommendations
        );
    }

    @Override
    @Transactional(readOnly = true)
    public SubjectAnalyticsResponse getSubjectAnalytics(Long userId, Long subjectId) {
        Subject subject = subjectRepository.findByIdAndUserId(subjectId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy môn học"));

        List<Exam.Status> completedStatuses = List.of(Exam.Status.SUBMITTED, Exam.Status.EXPIRED);
        List<Exam> subjectExams = examRepository.findByUserIdAndSubjectIdAndStatusInOrderBySubmittedAtAsc(
                userId, subjectId, completedStatuses);

        BigDecimal avgScore = calculateAverageScore(subjectExams);
        List<ExamQuestion> answered = examQuestionRepository.findCompletedByUserId(userId).stream()
                .filter(eq -> eq.getQuestion().getSubject().getId().equals(subjectId))
                .toList();

        long totalAns = answered.size();
        long correctAns = answered.stream().filter(eq -> Boolean.TRUE.equals(eq.getIsCorrect())).count();
        double accuracy = totalAns == 0 ? 0.0 : roundTwo((correctAns * 100.0) / totalAns);

        Map<Long, ChapterAccumulator> byChapter = new LinkedHashMap<>();
        for (ExamQuestion eq : answered) {
            Chapter ch = eq.getQuestion().getChapter();
            if (ch == null) continue;
            ChapterAccumulator acc = byChapter.computeIfAbsent(
                    ch.getId(), id -> new ChapterAccumulator(ch.getId(), ch.getName(), subject.getId(), subject.getName()));
            acc.total++;
            if (Boolean.TRUE.equals(eq.getIsCorrect())) acc.correct++;
        }

        List<SubjectAnalyticsResponse.ChapterStat> chapterStats = byChapter.values().stream()
                .map(acc -> {
                    double pct = roundTwo((acc.correct * 100.0) / acc.total);
                    boolean isWeak = acc.total >= MIN_SAMPLE_SIZE && pct < WEAK_ACCURACY_THRESHOLD;
                    return new SubjectAnalyticsResponse.ChapterStat(
                            acc.chapterId, acc.chapterName, acc.total, acc.correct, pct, isWeak);
                })
                .sorted(Comparator.comparingDouble(SubjectAnalyticsResponse.ChapterStat::accuracyPercent))
                .toList();

        List<DashboardResponse.ProgressPoint> progress = subjectExams.stream()
                .map(e -> new DashboardResponse.ProgressPoint(
                        e.getId(), e.getTitle(), subject.getName(),
                        e.getScore() != null ? e.getScore() : BigDecimal.ZERO, e.getSubmittedAt()))
                .toList();

        return new SubjectAnalyticsResponse(
                subject.getId(),
                subject.getName(),
                subjectExams.size(),
                subjectExams.size(),
                avgScore,
                accuracy,
                chapterStats,
                progress
        );
    }

    private List<DashboardResponse.WeakTopicItem> computeWeakTopics(List<ExamQuestion> answered) {
        Map<Long, ChapterAccumulator> map = new LinkedHashMap<>();
        for (ExamQuestion eq : answered) {
            Chapter ch = eq.getQuestion().getChapter();
            if (ch == null) continue;
            Subject sub = eq.getQuestion().getSubject();
            ChapterAccumulator acc = map.computeIfAbsent(
                    ch.getId(), id -> new ChapterAccumulator(ch.getId(), ch.getName(), sub.getId(), sub.getName()));
            acc.total++;
            if (Boolean.TRUE.equals(eq.getIsCorrect())) acc.correct++;
        }

        return map.values().stream()
                .filter(acc -> acc.total >= MIN_SAMPLE_SIZE)
                .map(acc -> new DashboardResponse.WeakTopicItem(
                        acc.subjectId,
                        acc.subjectName,
                        acc.chapterId,
                        acc.chapterName,
                        acc.total,
                        acc.correct,
                        roundTwo((acc.correct * 100.0) / acc.total)
                ))
                .filter(item -> item.accuracyPercent() < WEAK_ACCURACY_THRESHOLD)
                .sorted(Comparator.comparingDouble(DashboardResponse.WeakTopicItem::accuracyPercent))
                .limit(5)
                .toList();
    }

    private List<DashboardResponse.StudyRecommendation> buildRecommendations(List<DashboardResponse.WeakTopicItem> weakTopics) {
        List<DashboardResponse.StudyRecommendation> list = new ArrayList<>();
        for (DashboardResponse.WeakTopicItem topic : weakTopics) {
            int suggested = topic.accuracyPercent() < 40.0 ? 15 : 10;
            String advice = String.format(
                    "Tỷ lệ đúng ở chương \"%s\" (%s) mới đạt %.0f%% (%d/%d câu). Bạn nên ôn lại tài liệu chương này và luyện thêm %d câu.",
                    topic.chapterName(), topic.subjectName(), topic.accuracyPercent(),
                    topic.correctAnswered(), topic.totalAnswered(), suggested);
            list.add(new DashboardResponse.StudyRecommendation(
                    topic.subjectId(), topic.chapterId(), topic.chapterName(), advice, suggested));
        }
        return list;
    }

    private BigDecimal calculateAverageScore(List<Exam> exams) {
        List<BigDecimal> scores = exams.stream()
                .map(Exam::getScore)
                .filter(Objects::nonNull)
                .toList();
        if (scores.isEmpty()) return BigDecimal.ZERO;
        BigDecimal sum = scores.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(scores.size()), 2, RoundingMode.HALF_UP);
    }

    private double roundTwo(double val) {
        return Math.round(val * 100.0) / 100.0;
    }

    private static class ChapterAccumulator {
        final Long chapterId;
        final String chapterName;
        final Long subjectId;
        final String subjectName;
        long total = 0;
        long correct = 0;

        ChapterAccumulator(Long chapterId, String chapterName, Long subjectId, String subjectName) {
            this.chapterId = chapterId;
            this.chapterName = chapterName;
            this.subjectId = subjectId;
            this.subjectName = subjectName;
        }
    }
}
