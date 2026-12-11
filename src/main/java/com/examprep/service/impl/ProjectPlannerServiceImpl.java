package com.examprep.service.impl;

import com.examprep.dto.request.ProjectPlannerRequest;
import com.examprep.dto.response.ProjectPlannerResponse;
import com.examprep.entity.ProjectPlannerWorkspace;
import com.examprep.entity.User;
import com.examprep.exception.BadRequestException;
import com.examprep.repository.ProjectPlannerWorkspaceRepository;
import com.examprep.repository.UserRepository;
import com.examprep.service.ProjectPlannerService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ProjectPlannerServiceImpl implements ProjectPlannerService {

    private static final int MAX_WORKSPACE_BYTES = 2 * 1024 * 1024;
    private static final int MAX_RECORDS = 2000;
    private static final List<String> RECORD_SECTIONS = List.of(
            "objectives", "features", "tasks", "weekPlans", "risks", "weeklyLogs", "resources"
    );

    private final ProjectPlannerWorkspaceRepository workspaceRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    public ProjectPlannerServiceImpl(ProjectPlannerWorkspaceRepository workspaceRepository,
                                     UserRepository userRepository,
                                     ObjectMapper objectMapper) {
        this.workspaceRepository = workspaceRepository;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectPlannerResponse get(Long userId) {
        return workspaceRepository.findByUserId(userId)
                .map(workspace -> new ProjectPlannerResponse(parseWorkspace(workspace.getWorkspaceData()), workspace.getUpdatedAt()))
                .orElseGet(() -> new ProjectPlannerResponse(null, null));
    }

    @Override
    public JsonNode emptyWorkspace() {
        var workspace = objectMapper.createObjectNode();
        workspace.set("project", objectMapper.createObjectNode()
                .put("name", "")
                .put("domain", "")
                .put("executor", "")
                .put("guide", "")
                .put("mainGoal", "")
                .put("startDate", "")
                .put("projectWeeks", "15")
                .put("weeklyHours", "")
                .put("links", ""));
        RECORD_SECTIONS.forEach(workspace::putArray);
        return workspace;
    }

    @Override
    @Transactional
    public ProjectPlannerResponse save(Long userId, ProjectPlannerRequest request) {
        JsonNode data = request.workspace();
        validate(data);
        String serialized = data.toString();

        ProjectPlannerWorkspace workspace = workspaceRepository.findByUserId(userId)
                .orElseGet(() -> {
                    ProjectPlannerWorkspace created = new ProjectPlannerWorkspace();
                    created.setUser(userRepository.getReferenceById(userId));
                    return created;
                });
        workspace.setWorkspaceData(serialized);
        ProjectPlannerWorkspace saved = workspaceRepository.save(workspace);
        return new ProjectPlannerResponse(data, saved.getUpdatedAt());
    }

    private void validate(JsonNode data) {
        if (data == null || !data.isObject() || !data.path("project").isObject()) {
            throw new BadRequestException("Workspace phải chứa thông tin dự án hợp lệ");
        }

        int recordCount = 0;
        for (String section : RECORD_SECTIONS) {
            JsonNode records = data.get(section);
            if (records == null || !records.isArray()) {
                throw new BadRequestException("Danh sách " + section + " không hợp lệ");
            }
            recordCount += records.size();
            Set<String> ids = new HashSet<>();
            for (JsonNode record : records) {
                JsonNode id = record.path("id");
                if (!record.isObject() || !id.isTextual() || id.asText().isBlank() || !ids.add(id.asText())) {
                    throw new BadRequestException("Mỗi dòng trong " + section + " phải có mã định danh duy nhất");
                }
            }
        }
        if (recordCount > MAX_RECORDS) {
            throw new BadRequestException("Workspace không được vượt quá 2000 dòng dữ liệu");
        }
        if (data.toString().getBytes(StandardCharsets.UTF_8).length > MAX_WORKSPACE_BYTES) {
            throw new BadRequestException("Dung lượng workspace vượt quá 2MB");
        }
    }

    private JsonNode parseWorkspace(String value) {
        try {
            return objectMapper.readTree(value);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Dữ liệu workspace đã lưu không hợp lệ", exception);
        }
    }
}
