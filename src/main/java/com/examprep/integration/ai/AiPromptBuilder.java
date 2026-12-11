package com.examprep.integration.ai;

import com.examprep.config.AiProperties;
import com.examprep.dto.request.AiExplainRequest;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AiPromptBuilder {

    private final AiProperties aiProperties;

    public AiPromptBuilder(AiProperties aiProperties) {
        this.aiProperties = aiProperties;
    }

    public String buildGenerateSystemPrompt() {
        return """
                Bạn là trợ lý soạn đề trắc nghiệm cho sinh viên.
                Chỉ sử dụng thông tin trong ĐOẠN TÀI LIỆU được cung cấp.
                Không bịa đặt thông tin ngoài tài liệu.
                Trả về DUY NHẤT JSON hợp lệ theo schema sau, không thêm markdown hay văn bản thừa:
                {
                  "questions": [
                    {
                      "content": "Nội dung câu hỏi?",
                      "options": [
                        {"content": "Phương án A", "isCorrect": false},
                        {"content": "Phương án B", "isCorrect": true},
                        {"content": "Phương án C", "isCorrect": false},
                        {"content": "Phương án D", "isCorrect": false}
                      ],
                      "difficulty": "EASY|MEDIUM|HARD",
                      "explanation": "Giải thích ngắn gọn dựa trên tài liệu."
                    }
                  ]
                }
                Mỗi câu hỏi bắt buộc có 4 phương án và ĐÚNG 1 phương án có isCorrect = true.
                Ngôn ngữ: tiếng Việt.
                """;
    }

    public String buildGenerateUserPrompt(String extractedText, int count, String difficulty) {
        int maxChars = Math.max(1000, aiProperties.getMaxInputChars());
        String snippet = extractedText.length() > maxChars
                ? extractedText.substring(0, maxChars)
                : extractedText;

        String diffInstruction = "MIXED".equalsIgnoreCase(difficulty)
                ? "pha trộn giữa EASY, MEDIUM, HARD"
                : difficulty;

        return """
                ĐOẠN TÀI LIỆU:
                \"\"\"
                %s
                \"\"\"

                YÊU CẦU:
                - Sinh %d câu hỏi trắc nghiệm với độ khó: %s.
                - Mỗi câu có 4 phương án trả lời, chỉ có đúng 1 phương án đúng (isCorrect = true).
                - Mỗi câu phải có explanation ngắn gọn trích từ nội dung tài liệu trên.
                - Trả về JSON đúng schema quy định.
                """.formatted(snippet, count, diffInstruction);
    }

    public String buildExplainSystemPrompt() {
        return """
                Bạn là trợ lý giải thích đáp án trắc nghiệm có căn cứ.
                Chỉ giải thích dựa trên thông tin chắc chắn hoặc ngữ cảnh được cung cấp.
                Nếu thiếu ngữ cảnh hoặc không chắc chắn, phải đặt "grounded": false và nêu rõ giới hạn.
                Trả về DUY NHẤT JSON hợp lệ theo schema sau:
                {
                  "correctExplanation": "Lý do đáp án đúng là chính xác...",
                  "wrongExplanations": [
                    {"option": "Nội dung phương án sai", "reason": "Lý do sai..."}
                  ],
                  "keyPoints": ["Điểm kiến thức cần nhớ 1", "Điểm kiến thức cần nhớ 2"],
                  "grounded": true
                }
                Ngôn ngữ: tiếng Việt.
                """;
    }

    public String buildExplainUserPrompt(AiExplainRequest req) {
        List<String> opts = req.options() != null ? req.options() : List.of();
        String context = (req.context() != null && !req.context().isBlank())
                ? req.context()
                : "(Không có đoạn tài liệu đính kèm)";

        return """
                CÂU HỎI: %s
                CÁC PHƯƠNG ÁN: %s
                ĐÁP ÁN ĐÚNG: %s
                ĐÁP ÁN NGƯỜI DÙNG CHỌN: %s
                NGỮ CẢNH TÀI LIỆU:
                \"\"\"
                %s
                \"\"\"

                Hãy giải thích vì sao đáp án đúng là đúng, vì sao các phương án còn lại sai, và tóm tắt 2-3 điểm cần nhớ.
                """.formatted(
                req.questionContent(),
                String.join(" | ", opts),
                req.correctAnswer(),
                req.selectedAnswer() != null ? req.selectedAnswer() : "(Chưa chọn)",
                context
        );
    }
}
