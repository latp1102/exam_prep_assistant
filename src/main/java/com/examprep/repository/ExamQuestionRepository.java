package com.examprep.repository;

import com.examprep.entity.ExamQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExamQuestionRepository extends JpaRepository<ExamQuestion, Long> {

    List<ExamQuestion> findByExamIdOrderByQuestionOrderAsc(Long examId);

    Optional<ExamQuestion> findByExamIdAndQuestionId(Long examId, Long questionId);

    boolean existsByQuestionId(Long questionId);

    @Query("SELECT CASE WHEN COUNT(eq) > 0 THEN true ELSE false END " +
           "FROM ExamQuestion eq WHERE eq.question.id = :questionId AND eq.exam.status <> 'IN_PROGRESS'")
    boolean existsInSubmittedExam(@Param("questionId") Long questionId);

    @Query("SELECT eq FROM ExamQuestion eq " +
           "JOIN FETCH eq.question q " +
           "LEFT JOIN FETCH q.chapter c " +
           "LEFT JOIN FETCH q.subject s " +
           "WHERE eq.exam.user.id = :userId AND eq.exam.status IN ('SUBMITTED', 'EXPIRED')")
    List<ExamQuestion> findCompletedByUserId(@Param("userId") Long userId);
}
