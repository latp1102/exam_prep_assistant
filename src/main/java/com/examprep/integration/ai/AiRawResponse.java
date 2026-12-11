package com.examprep.integration.ai;

public record AiRawResponse(
        String content,
        Integer promptTokens,
        Integer completionTokens,
        String model
) {}
