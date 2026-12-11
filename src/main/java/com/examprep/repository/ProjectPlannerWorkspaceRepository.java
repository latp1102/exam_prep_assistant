package com.examprep.repository;

import com.examprep.entity.ProjectPlannerWorkspace;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProjectPlannerWorkspaceRepository extends JpaRepository<ProjectPlannerWorkspace, Long> {
    Optional<ProjectPlannerWorkspace> findByUserId(Long userId);
}
