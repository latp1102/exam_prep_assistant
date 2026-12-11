package com.examprep.integration.ai;

public interface AiClient {
    String getProviderName();
    AiRawResponse call(String systemPrompt, String userPrompt);
}
