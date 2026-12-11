package com.examprep.repository;

import com.examprep.entity.Question;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

    Optional<Question> findByIdAndUserIdAndStatus(Long id, Long userId, Question.Status status);

    Optional<Question> findByIdAndUserId(Long id, Long userId);

    long countByUserIdAndStatus(Long userId, Question.Status status);

    long countByUserIdAndSubjectIdAndStatus(Long userId, Long subjectId, Question.Status status);

    @Query("SELECT q FROM Question q WHERE q.user.id = :userId AND q.status = 'ACTIVE' " +
           "AND (:subjectId IS NULL OR q.subject.id = :subjectId) " +
           "AND (:chapterId IS NULL OR q.chapter.id = :chapterId) " +
           "AND (:difficulty IS NULL OR q.difficulty = :difficulty) " +
           "AND (:keyword IS NULL OR :keyword = '' OR LOWER(q.content) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Question> searchActiveQuestions(
            @Param("userId") Long userId,
            @Param("subjectId") Long subjectId,
            @Param("chapterId") Long chapterId,
            @Param("difficulty") Question.Difficulty difficulty,
            @Param("keyword") String keyword,
            Pageable pageable);

    @Query("SELECT q FROM Question q WHERE q.user.id = :userId AND q.status = 'ACTIVE' " +
           "AND q.subject.id = :subjectId " +
           "AND (:chapterId IS NULL OR q.chapter.id = :chapterId) " +
           "AND (:difficulty IS NULL OR q.difficulty = :difficulty)")
    List<Question> findCandidatesForExam(
            @Param("userId") Long userId,
            @Param("subjectId") Long subjectId,
            @Param("chapterId") Long chapterId,
            @Param("difficulty") Question.Difficulty difficulty);
}
