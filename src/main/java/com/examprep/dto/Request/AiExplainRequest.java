package com.examprep.dto.request;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record AiExplainRequest(
        Long questionId,

        @NotBlank(message = "Nội dung câu hỏi không được để trống")
        String questionContent,

        List<String> options,

        @NotBlank(message = "Đáp án đúng không được để trống")
        String correctAnswer,

        String selectedAnswer,

        String context
) {}
