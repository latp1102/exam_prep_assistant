package com.examprep.repository;

import com.examprep.entity.Material;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MaterialRepository extends JpaRepository<Material, Long> {

    Optional<Material> findByIdAndUserId(Long id, Long userId);

    long countByUserId(Long userId);

    long countBySubjectId(Long subjectId);

    @Query("SELECT m FROM Material m WHERE m.user.id = :userId " +
           "AND (:subjectId IS NULL OR m.subject.id = :subjectId) " +
           "AND (:chapterId IS NULL OR m.chapter.id = :chapterId) " +
           "AND (:status IS NULL OR m.status = :status) " +
           "AND (:keyword IS NULL OR :keyword = '' OR LOWER(m.originalFilename) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Material> searchMaterials(
            @Param("userId") Long userId,
            @Param("subjectId") Long subjectId,
            @Param("chapterId") Long chapterId,
            @Param("status") Material.Status status,
            @Param("keyword") String keyword,
            Pageable pageable);
}
