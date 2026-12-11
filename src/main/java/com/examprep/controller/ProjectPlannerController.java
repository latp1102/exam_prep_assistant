package com.examprep.controller;

import com.examprep.dto.request.ProjectPlannerRequest;
import com.examprep.dto.response.ApiResponse;
import com.examprep.dto.response.ProjectPlannerResponse;
import com.examprep.security.SecurityUtils;
import com.examprep.service.impl.ProjectPlannerExcelService;
import com.examprep.service.ProjectPlannerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/project-planner")
public class ProjectPlannerController {

    private final ProjectPlannerService projectPlannerService;
    private final ProjectPlannerExcelService excelService;

    public ProjectPlannerController(ProjectPlannerService projectPlannerService,
                                    ProjectPlannerExcelService excelService) {
        this.projectPlannerService = projectPlannerService;
        this.excelService = excelService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<ProjectPlannerResponse>> get() {
        return ResponseEntity.ok(ApiResponse.ok(projectPlannerService.get(SecurityUtils.getCurrentUserId())));
    }

    @PutMapping
    public ResponseEntity<ApiResponse<ProjectPlannerResponse>> save(
            @Valid @RequestBody ProjectPlannerRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Đã lưu kế hoạch dự án",
                projectPlannerService.save(SecurityUtils.getCurrentUserId(), request)));
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ProjectPlannerResponse>> importWorkbook(
            @RequestParam("file") MultipartFile file) {
        var workspace = excelService.importWorkbook(file);
        var request = new ProjectPlannerRequest(workspace);
        return ResponseEntity.ok(ApiResponse.ok("Đã nhập dữ liệu từ file Excel",
                projectPlannerService.save(SecurityUtils.getCurrentUserId(), request)));
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportWorkbook() {
        var saved = projectPlannerService.get(SecurityUtils.getCurrentUserId());
        var workspace = saved.workspace() == null ? projectPlannerService.emptyWorkspace() : saved.workspace();
        byte[] file = excelService.exportWorkbook(workspace);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"project-planner.xlsx\"")
                .body(file);
    }
}
