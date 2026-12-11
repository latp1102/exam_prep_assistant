package com.examprep.repository;

import com.examprep.entity.Exam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExamRepository extends JpaRepository<Exam, Long> {

    Optional<Exam> findByIdAndUserId(Long id, Long userId);

    Page<Exam> findByUserIdOrderByStartedAtDesc(Long userId, Pageable pageable);

    Page<Exam> findByUserIdAndSubjectIdOrderByStartedAtDesc(Long userId, Long subjectId, Pageable pageable);

    List<Exam> findByUserIdAndStatusInOrderBySubmittedAtAsc(Long userId, List<Exam.Status> statuses);

    List<Exam> findByUserIdAndSubjectIdAndStatusInOrderBySubmittedAtAsc(
            Long userId, Long subjectId, List<Exam.Status> statuses);

    long countByUserId(Long userId);

    long countByUserIdAndStatusIn(Long userId, List<Exam.Status> statuses);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Exam e SET e.status = :newStatus, e.score = :score, " +
           "e.correctCount = :correctCount, e.wrongCount = :wrongCount, e.submittedAt = :submittedAt " +
           "WHERE e.id = :examId AND e.user.id = :userId AND e.status = 'IN_PROGRESS'")
    int submitIfInProgress(
            @Param("examId") Long examId,
            @Param("userId") Long userId,
            @Param("newStatus") Exam.Status newStatus,
            @Param("score") BigDecimal score,
            @Param("correctCount") int correctCount,
            @Param("wrongCount") int wrongCount,
            @Param("submittedAt") LocalDateTime submittedAt);
}
