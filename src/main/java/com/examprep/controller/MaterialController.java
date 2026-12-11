package com.examprep.controller;

import com.examprep.dto.response.ApiResponse;
import com.examprep.dto.response.MaterialResponse;
import com.examprep.dto.response.PageResponse;
import com.examprep.entity.Material;
import com.examprep.security.SecurityUtils;
import com.examprep.service.MaterialService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/materials")
public class MaterialController {

    private final MaterialService materialService;

    public MaterialController(MaterialService materialService) {
        this.materialService = materialService;
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<MaterialResponse>> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("subjectId") Long subjectId,
            @RequestParam(value = "chapterId", required = false) Long chapterId) {
        MaterialResponse res = materialService.upload(SecurityUtils.getCurrentUserId(), file, subjectId, chapterId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Tải lên tài liệu thành công, đang trích xuất nội dung", res));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<MaterialResponse>>> list(
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) Long chapterId,
            @RequestParam(required = false) Material.Status status,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        int safeSize = Math.min(Math.max(size, 1), 100);
        Pageable pageable = PageRequest.of(Math.max(page, 0), safeSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(ApiResponse.ok(
                materialService.list(SecurityUtils.getCurrentUserId(), subjectId, chapterId, status, q, pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MaterialResponse>> detail(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(materialService.getDetail(SecurityUtils.getCurrentUserId(), id)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        materialService.delete(SecurityUtils.getCurrentUserId(), id);
        return ResponseEntity.noContent().build();
    }
}
