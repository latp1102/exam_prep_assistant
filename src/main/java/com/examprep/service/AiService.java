package com.examprep.service;

import com.examprep.dto.request.AiApproveQuestionsRequest;
import com.examprep.dto.request.AiExplainRequest;
import com.examprep.dto.request.AiGenerateQuestionsRequest;
import com.examprep.dto.response.AiApproveResponse;
import com.examprep.dto.response.AiExplainResponse;
import com.examprep.dto.response.AiGeneratePreviewResponse;

public interface AiService {
    AiGeneratePreviewResponse generatePreview(Long userId, AiGenerateQuestionsRequest request);
    AiApproveResponse approveAndSave(Long userId, AiApproveQuestionsRequest request);
    AiExplainResponse explainAnswer(Long userId, AiExplainRequest request);
}
