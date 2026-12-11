package com.examprep.service;

import com.examprep.dto.request.ProjectPlannerRequest;
import com.examprep.dto.response.ProjectPlannerResponse;
import com.fasterxml.jackson.databind.JsonNode;

public interface ProjectPlannerService {
    ProjectPlannerResponse get(Long userId);
    ProjectPlannerResponse save(Long userId, ProjectPlannerRequest request);
    JsonNode emptyWorkspace();
}
