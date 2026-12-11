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
public class GeminiAiClient implements AiClient {

    private final AiProperties aiProperties;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public GeminiAiClient(AiProperties aiProperties, ObjectMapper objectMapper) {
        this.aiProperties = aiProperties;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(Math.min(aiProperties.getTimeoutMs(), 10000)))
                .build();
    }

    @Override
    public String getProviderName() {
        return "gemini";
    }

    @Override
    public AiRawResponse call(String systemPrompt, String userPrompt) {
        String apiKey = aiProperties.getApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            throw new AiProviderCallException("AI_API_KEY chưa được cấu hình trên máy chủ", 503, false, false, null);
        }

        String model = aiProperties.getModel();
        String endpoint = String.format("%s/models/%s:generateContent?key=%s",
                aiProperties.getGeminiBaseUrl(), model, apiKey);

        Map<String, Object> body = Map.of(
                "systemInstruction", Map.of(
                        "parts", List.of(Map.of("text", systemPrompt))
                ),
                "contents", List.of(
                        Map.of("role", "user", "parts", List.of(Map.of("text", userPrompt)))
                ),
                "generationConfig", Map.of(
                        "temperature", 0.3,
                        "responseMimeType", "application/json"
                )
        );

        try {
            String jsonBody = objectMapper.writeValueAsString(body);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .timeout(Duration.ofMillis(aiProperties.getTimeoutMs()))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();

            if (status == 429) {
                throw new AiProviderCallException("AI provider vượt giới hạn quota (429)", 429, false, true, null);
            }
            if (status >= 400) {
                throw new AiProviderCallException("Gemini API trả về lỗi HTTP " + status, status, false, false, null);
            }

            JsonNode root = objectMapper.readTree(response.body());
            JsonNode candidates = root.path("candidates");
            if (!candidates.isArray() || candidates.isEmpty()) {
                throw new AiProviderCallException("Gemini không trả về nội dung hợp lệ", 502, false, false, null);
            }

            String text = candidates.get(0).path("content").path("parts").get(0).path("text").asText("");
            JsonNode usage = root.path("usageMetadata");
            Integer promptTokens = usage.has("promptTokenCount") ? usage.get("promptTokenCount").asInt() : null;
            Integer completionTokens = usage.has("candidatesTokenCount") ? usage.get("candidatesTokenCount").asInt() : null;

            return new AiRawResponse(text, promptTokens, completionTokens, model);
        } catch (HttpTimeoutException e) {
            throw new AiProviderCallException("Kết nối Gemini API bị quá thời gian chờ", 504, true, false, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AiProviderCallException("Yêu cầu AI bị gián đoạn", 503, false, false, e);
        } catch (IOException e) {
            throw new AiProviderCallException("Lỗi kết nối tới Gemini API: " + e.getMessage(), 503, false, false, e);
        }
    }
}
