package com.examprep.controller;

import com.examprep.dto.request.CreateExamRequest;
import com.examprep.dto.request.SaveExamAnswerRequest;
import com.examprep.dto.response.ApiResponse;
import com.examprep.dto.response.ExamResponse;
import com.examprep.dto.response.ExamSummaryResponse;
import com.examprep.dto.response.PageResponse;
import com.examprep.security.SecurityUtils;
import com.examprep.service.ExamService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/exams")
public class ExamController {

    private final ExamService examService;

    public ExamController(ExamService examService) {
        this.examService = examService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ExamResponse>> create(@Valid @RequestBody CreateExamRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Tạo bài thi thành công",
                        examService.createExam(SecurityUtils.getCurrentUserId(), request)));
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<PageResponse<ExamSummaryResponse>>> history(
            @RequestParam(required = false) Long subjectId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        int safeSize = Math.min(Math.max(size, 1), 100);
        Pageable pageable = PageRequest.of(Math.max(page, 0), safeSize);
        return ResponseEntity.ok(ApiResponse.ok(
                examService.getHistory(SecurityUtils.getCurrentUserId(), subjectId, pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ExamResponse>> getExam(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(examService.getExam(SecurityUtils.getCurrentUserId(), id)));
    }

    @PutMapping("/{id}/answers")
    public ResponseEntity<ApiResponse<ExamResponse>> saveAnswer(
            @PathVariable Long id,
            @Valid @RequestBody SaveExamAnswerRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Đã lưu câu trả lời",
                examService.saveAnswer(SecurityUtils.getCurrentUserId(), id, request)));
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<ApiResponse<ExamResponse>> submit(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Đã nộp bài và chấm điểm",
                examService.submitExam(SecurityUtils.getCurrentUserId(), id)));
    }
}
