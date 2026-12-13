package com.examprep.repository;

import com.examprep.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    long countByStatus(User.Status status);
    long countByRole(User.Role role);
    long countByCreatedAtAfter(java.time.LocalDateTime createdAt);

    @Query(value = "SELECT u FROM User u " +
            "WHERE (:keyword IS NULL OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "AND (:status IS NULL OR u.status = :status) " +
            "AND (:role IS NULL OR u.role = :role)",
            countQuery = "SELECT COUNT(u) FROM User u " +
                    "WHERE (:keyword IS NULL OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
                    "OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
                    "AND (:status IS NULL OR u.status = :status) " +
                    "AND (:role IS NULL OR u.role = :role)")
    Page<User> searchForAdmin(@Param("keyword") String keyword,
                              @Param("status") User.Status status,
                              @Param("role") User.Role role,
                              Pageable pageable);
}
