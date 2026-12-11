package com.examprep.integration.ai;

import com.examprep.config.AiProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Component
public class OpenAiClient implements AiClient {

    private final AiProperties aiProperties;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public OpenAiClient(AiProperties aiProperties, ObjectMapper objectMapper) {
        this.aiProperties = aiProperties;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(Math.min(aiProperties.getTimeoutMs(), 10000)))
                .build();
    }

    @Override
    public String getProviderName() {
        return "openai";
    }

    @Override
    public AiRawResponse call(String systemPrompt, String userPrompt) {
        String apiKey = aiProperties.getApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            throw new AiProviderCallException("AI_API_KEY chưa được cấu hình trên máy chủ", 503, false, false, null);
        }

        String model = aiProperties.getModel();
        String endpoint = aiProperties.getOpenaiBaseUrl() + "/chat/completions";

        Map<String, Object> body = Map.of(
                "model", model,
                "temperature", 0.3,
                "response_format", Map.of("type", "json_object"),
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userPrompt)
                )
        );

        try {
            String jsonBody = objectMapper.writeValueAsString(body);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .timeout(Duration.ofMillis(aiProperties.getTimeoutMs()))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();

            if (status == 429) {
                throw new AiProviderCallException("OpenAI API vượt giới hạn quota (429)", 429, false, true, null);
            }
            if (status >= 400) {
                throw new AiProviderCallException("OpenAI API trả về lỗi HTTP " + status, status, false, false, null);
            }

            JsonNode root = objectMapper.readTree(response.body());
            JsonNode choices = root.path("choices");
            if (!choices.isArray() || choices.isEmpty()) {
                throw new AiProviderCallException("OpenAI không trả về nội dung hợp lệ", 502, false, false, null);
            }

            String text = choices.get(0).path("message").path("content").asText("");
            JsonNode usage = root.path("usage");
            Integer promptTokens = usage.has("prompt_tokens") ? usage.get("prompt_tokens").asInt() : null;
            Integer completionTokens = usage.has("completion_tokens") ? usage.get("completion_tokens").asInt() : null;

            return new AiRawResponse(text, promptTokens, completionTokens, model);
        } catch (HttpTimeoutException e) {
            throw new AiProviderCallException("Kết nối OpenAI API bị quá thời gian chờ", 504, true, false, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AiProviderCallException("Yêu cầu AI bị gián đoạn", 503, false, false, e);
        } catch (IOException e) {
            throw new AiProviderCallException("Lỗi kết nối tới OpenAI API: " + e.getMessage(), 503, false, false, e);
        }
    }
}
