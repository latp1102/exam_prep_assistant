package com.examprep.repository;

import com.examprep.entity.Subject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SubjectRepository extends JpaRepository<Subject, Long> {

    Optional<Subject> findByIdAndUserId(Long id, Long userId);

    Optional<Subject> findByUserIdAndName(Long userId, String name);

    boolean existsByUserIdAndNameIgnoreCase(Long userId, String name);

    boolean existsByUserIdAndNameIgnoreCaseAndIdNot(Long userId, String name, Long id);

    long countByUserId(Long userId);

    @Query("SELECT s FROM Subject s WHERE s.user.id = :userId " +
           "AND (:keyword IS NULL OR :keyword = '' OR LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Subject> searchByUserId(@Param("userId") Long userId, @Param("keyword") String keyword, Pageable pageable);
}
