package com.examprep.integration.ai;

import com.examprep.dto.response.AiExplainResponse;
import com.examprep.dto.response.AiGeneratePreviewResponse;
import com.examprep.entity.Question;
import com.examprep.exception.AIServiceException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class AiResponseValidator {

    private final ObjectMapper objectMapper;

    public AiResponseValidator(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public ValidatedPreview parseAndValidateQuestions(String rawJson, int requestedCount) {
        String cleaned = stripMarkdownFence(rawJson);
        JsonNode root;
        try {
            root = objectMapper.readTree(cleaned);
        } catch (Exception e) {
            throw new AIServiceException(HttpStatus.BAD_GATEWAY, "AI_INVALID_RESPONSE",
                    "AI trả về JSON không hợp lệ, không thể phân tích");
        }

        JsonNode questionsNode = root.path("questions");
        if (!questionsNode.isArray() || questionsNode.isEmpty()) {
            throw new AIServiceException(HttpStatus.BAD_GATEWAY, "AI_INVALID_RESPONSE",
                    "AI không trả về danh sách câu hỏi hợp lệ");
        }

        List<AiGeneratePreviewResponse.PreviewQuestion> valid = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        Set<String> seenContents = new HashSet<>();

        int index = 0;
        for (JsonNode qNode : questionsNode) {
            index++;
            if (valid.size() >= requestedCount) {
                break;
            }

            String content = qNode.path("content").asText("").trim();
            if (content.length() < 5) {
                warnings.add("Câu #" + index + " bị loại: nội dung quá ngắn hoặc rỗng");
                continue;
            }

            String normalizedKey = content.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
            if (!seenContents.add(normalizedKey)) {
                warnings.add("Câu #" + index + " bị loại: trùng lặp nội dung");
                continue;
            }

            JsonNode optsNode = qNode.path("options");
            if (!optsNode.isArray() || optsNode.size() < 2 || optsNode.size() > 6) {
                warnings.add("Câu #" + index + " bị loại: số lượng phương án phải từ 2 đến 6");
                continue;
            }

            List<AiGeneratePreviewResponse.PreviewOption> options = new ArrayList<>();
            int correctCount = 0;
            boolean optionInvalid = false;

            for (JsonNode oNode : optsNode) {
                String optContent = oNode.path("content").asText("").trim();
                if (optContent.isEmpty() || !oNode.has("isCorrect") || !oNode.get("isCorrect").isBoolean()) {
                    optionInvalid = true;
                    break;
                }
                boolean isCorrect = oNode.get("isCorrect").asBoolean();
                if (isCorrect) correctCount++;
                options.add(new AiGeneratePreviewResponse.PreviewOption(optContent, isCorrect));
            }

            if (optionInvalid || correctCount != 1) {
                warnings.add("Câu #" + index + " bị loại: phải có đúng 1 đáp án đúng");
                continue;
            }

            Question.Difficulty difficulty = parseDifficulty(qNode.path("difficulty").asText("MEDIUM"));
            String explanation = qNode.path("explanation").asText("").trim();
            if (explanation.isEmpty()) {
                explanation = "Dựa trên nội dung tài liệu đã tải lên.";
            }

            valid.add(new AiGeneratePreviewResponse.PreviewQuestion(content, options, difficulty, explanation));
        }

        if (valid.isEmpty()) {
            throw new AIServiceException(HttpStatus.BAD_GATEWAY, "AI_INVALID_RESPONSE",
                    "Không có câu hỏi nào từ AI đạt chuẩn kiểm tra: " + String.join("; ", warnings));
        }

        if (valid.size() < requestedCount) {
            warnings.add("AI trả về " + valid.size() + "/" + requestedCount + " câu hợp lệ.");
        }

        return new ValidatedPreview(valid, warnings);
    }

    public AiExplainResponse parseAndValidateExplanation(String rawJson, boolean hasContext) {
        String cleaned = stripMarkdownFence(rawJson);
        JsonNode root;
        try {
            root = objectMapper.readTree(cleaned);
        } catch (Exception e) {
            throw new AIServiceException(HttpStatus.BAD_GATEWAY, "AI_INVALID_RESPONSE",
                    "AI trả về dữ liệu giải thích không đúng định dạng JSON");
        }

        String correctExp = root.path("correctExplanation").asText("").trim();
        if (correctExp.isEmpty()) {
            throw new AIServiceException(HttpStatus.BAD_GATEWAY, "AI_INVALID_RESPONSE",
                    "Phản hồi giải thích của AI bị thiếu nội dung chính");
        }

        List<AiExplainResponse.WrongOptionExplanation> wrongList = new ArrayList<>();
        JsonNode wrongNode = root.path("wrongExplanations");
        if (wrongNode.isArray()) {
            for (JsonNode item : wrongNode) {
                String opt = item.path("option").asText("").trim();
                String reason = item.path("reason").asText("").trim();
                if (!opt.isEmpty() && !reason.isEmpty()) {
                    wrongList.add(new AiExplainResponse.WrongOptionExplanation(opt, reason));
                }
            }
        }

        List<String> keyPoints = new ArrayList<>();
        JsonNode kpNode = root.path("keyPoints");
        if (kpNode.isArray()) {
            for (JsonNode kp : kpNode) {
                String text = kp.asText("").trim();
                if (!text.isEmpty()) keyPoints.add(text);
            }
        }

        boolean modelGrounded = root.path("grounded").asBoolean(hasContext);
        boolean grounded = hasContext && modelGrounded;
        String disclaimer = grounded
                ? "Giải thích được đối chiếu với ngữ cảnh tài liệu học tập."
                : "Giải thích mang tính tham khảo do chưa có đầy đủ trích đoạn tài liệu gốc.";

        return new AiExplainResponse(correctExp, wrongList, keyPoints, grounded, disclaimer);
    }

    private Question.Difficulty parseDifficulty(String raw) {
        try {
            return Question.Difficulty.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (Exception e) {
            return Question.Difficulty.MEDIUM;
        }
    }

    private String stripMarkdownFence(String raw) {
        if (raw == null) return "";
        String trimmed = raw.trim();
        if (trimmed.startsWith("```")) {
            trimmed = trimmed.replaceFirst("^```[a-zA-Z]*\\r?\\n?", "");
            trimmed = trimmed.replaceFirst("\\r?\\n?```$", "");
        }
        return trimmed.trim();
    }

    public record ValidatedPreview(
            List<AiGeneratePreviewResponse.PreviewQuestion> questions,
            List<String> warnings
    ) {}
}
