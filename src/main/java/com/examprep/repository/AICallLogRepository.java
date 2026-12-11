package com.examprep.repository;

import com.examprep.entity.AICallLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface AICallLogRepository extends JpaRepository<AICallLog, Long> {

    @Query("SELECT COUNT(l) FROM AICallLog l WHERE l.user.id = :userId AND l.createdAt >= :since")
    long countCallsSince(@Param("userId") Long userId, @Param("since") LocalDateTime since);
}
