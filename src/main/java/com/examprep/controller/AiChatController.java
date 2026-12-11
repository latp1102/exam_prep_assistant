package com.examprep.controller;

import com.examprep.dto.request.AiChatRequest;
import com.examprep.dto.response.AiChatResponse;
import com.examprep.dto.response.ApiResponse;
import com.examprep.security.SecurityUtils;
import com.examprep.service.AiChatService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ai/chat")
public class AiChatController {

    private final AiChatService aiChatService;

    public AiChatController(AiChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AiChatResponse>> chat(@Valid @RequestBody AiChatRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                aiChatService.chat(SecurityUtils.getCurrentUserId(), request)));
    }
}
