package com.examprep.service;

import com.examprep.dto.request.AiChatRequest;
import com.examprep.dto.response.AiChatResponse;

public interface AiChatService {
    AiChatResponse chat(Long userId, AiChatRequest request);
}
