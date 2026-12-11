package com.examprep.integration.ai;

import com.examprep.dto.response.AiExplainResponse;
import com.examprep.dto.response.AiGeneratePreviewResponse;
import com.examprep.exception.AIServiceException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;

class AiResponseValidatorTest {

    private AiResponseValidator validator;

    @BeforeEach
    void setUp() {
        validator = new AiResponseValidator(new ObjectMapper());
    }

    @Test
    void parseValidMarkdownWrappedJson_filtersDuplicatesAndCapsCount() {
        String json = """
                ```json
                {
                  "questions": [
                    {
                      "content": "Java 17 là phiên bản LTS nào?",
                      "options": [
                        {"content": "LTS 2021", "isCorrect": true},
                        {"content": "LTS 2018", "isCorrect": false}
                      ],
                      "difficulty": "EASY",
                      "explanation": "Java 17 phát hành tháng 9/2021."
                    },
                    {
                      "content": "Java 17 là phiên bản LTS nào?",
                      "options": [
                        {"content": "LTS 2021", "isCorrect": true},
                        {"content": "LTS 2018", "isCorrect": false}
                      ],
                      "difficulty": "EASY",
                      "explanation": "Trùng lặp"
                    },
                    {
                      "content": "Câu lỗi có 2 đáp án đúng?",
                      "options": [
                        {"content": "A", "isCorrect": true},
                        {"content": "B", "isCorrect": true}
                      ],
                      "difficulty": "MEDIUM",
                      "explanation": "Sai rule"
                    },
                    {
                      "content": "Spring Boot dùng annotation nào để cấu hình REST controller?",
                      "options": [
                        {"content": "@Service", "isCorrect": false},
                        {"content": "@RestController", "isCorrect": true}
                      ],
                      "difficulty": "MEDIUM",
                      "explanation": "Dùng @RestController."
                    }
                  ]
                }
                ```
                """;

        AiResponseValidator.ValidatedPreview result = validator.parseAndValidateQuestions(json, 5);
        assertEquals(2, result.questions().size());
        assertFalse(result.warnings().isEmpty());
        assertEquals("Java 17 là phiên bản LTS nào?", result.questions().get(0).content());
    }

    @Test
    void parseAllInvalidQuestions_throws502() {
        String json = """
                {
                  "questions": [
                    {
                      "content": "Câu thiếu đáp án đúng?",
                      "options": [
                        {"content": "A", "isCorrect": false},
                        {"content": "B", "isCorrect": false}
                      ],
                      "difficulty": "EASY",
                      "explanation": "Không có đáp án đúng"
                    }
                  ]
                }
                """;

        AIServiceException ex = assertThrows(AIServiceException.class,
                () -> validator.parseAndValidateQuestions(json, 1));
        assertEquals(HttpStatus.BAD_GATEWAY, ex.getStatus());
        assertEquals("AI_INVALID_RESPONSE", ex.getErrorCode());
    }

    @Test
    void parseExplanation_respectsGroundingFlag() {
        String json = """
                {
                  "correctExplanation": "Đúng vì A là chuẩn.",
                  "wrongExplanations": [{"option": "B", "reason": "Sai khái niệm"}],
                  "keyPoints": ["Nhớ khái niệm A"],
                  "grounded": true
                }
                """;
        AiExplainResponse withoutContext = validator.parseAndValidateExplanation(json, false);
        assertFalse(withoutContext.grounded());

        AiExplainResponse withContext = validator.parseAndValidateExplanation(json, true);
        assertTrue(withContext.grounded());
    }
}
