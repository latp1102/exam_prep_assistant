package com.examprep.controller;

import com.examprep.dto.request.ChapterRequest;
import com.examprep.dto.response.ApiResponse;
import com.examprep.dto.response.ChapterResponse;
import com.examprep.security.SecurityUtils;
import com.examprep.service.ChapterService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/chapters")
public class ChapterController {

    private final ChapterService chapterService;

    public ChapterController(ChapterService chapterService) {
        this.chapterService = chapterService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ChapterResponse>>> listBySubject(@RequestParam Long subjectId) {
        return ResponseEntity.ok(ApiResponse.ok(
                chapterService.listBySubject(SecurityUtils.getCurrentUserId(), subjectId)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ChapterResponse>> create(@Valid @RequestBody ChapterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Tạo chương học thành công",
                        chapterService.create(SecurityUtils.getCurrentUserId(), request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ChapterResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody ChapterRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Cập nhật chương học thành công",
                chapterService.update(SecurityUtils.getCurrentUserId(), id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        chapterService.delete(SecurityUtils.getCurrentUserId(), id);
        return ResponseEntity.noContent().build();
    }
}
