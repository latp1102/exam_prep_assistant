package com.examprep.controller;

import com.examprep.dto.request.AiApproveQuestionsRequest;
import com.examprep.dto.request.AiExplainRequest;
import com.examprep.dto.request.AiGenerateQuestionsRequest;
import com.examprep.dto.response.AiApproveResponse;
import com.examprep.dto.response.AiExplainResponse;
import com.examprep.dto.response.AiGeneratePreviewResponse;
import com.examprep.dto.response.ApiResponse;
import com.examprep.security.SecurityUtils;
import com.examprep.service.AiService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/questions/generate")
    public ResponseEntity<ApiResponse<AiGeneratePreviewResponse>> generate(
            @Valid @RequestBody AiGenerateQuestionsRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Đã sinh câu hỏi xem trước",
                aiService.generatePreview(SecurityUtils.getCurrentUserId(), request)));
    }

    @PostMapping("/questions/approve")
    public ResponseEntity<ApiResponse<AiApproveResponse>> approve(
            @Valid @RequestBody AiApproveQuestionsRequest request) {
        AiApproveResponse res = aiService.approveAndSave(SecurityUtils.getCurrentUserId(), request);
        return ResponseEntity.ok(ApiResponse.ok("Đã lưu " + res.savedCount() + " câu hỏi vào ngân hàng", res));
    }

    @PostMapping("/explain")
    public ResponseEntity<ApiResponse<AiExplainResponse>> explain(@Valid @RequestBody AiExplainRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(aiService.explainAnswer(SecurityUtils.getCurrentUserId(), request)));
    }
}
