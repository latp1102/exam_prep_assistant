package com.examprep.repository;

import com.examprep.entity.Chapter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChapterRepository extends JpaRepository<Chapter, Long> {

    List<Chapter> findBySubjectIdOrderByOrderIndexAscIdAsc(Long subjectId);

    Page<Chapter> findBySubjectId(Long subjectId, Pageable pageable);

    Optional<Chapter> findByIdAndSubjectUserId(Long id, Long userId);

    boolean existsBySubjectIdAndNameIgnoreCase(Long subjectId, String name);

    boolean existsBySubjectIdAndNameIgnoreCaseAndIdNot(Long subjectId, String name, Long id);

    long countBySubjectId(Long subjectId);
}
