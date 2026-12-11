package com.examprep.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record AiGenerateQuestionsRequest(
        @NotNull(message = "subjectId không được để trống")
        Long subjectId,

        @NotNull(message = "materialId không được để trống")
        Long materialId,

        Long chapterId,

        @NotNull(message = "Số lượng câu hỏi không được để trống")
        @Min(value = 1, message = "Số lượng câu hỏi tối thiểu là 1")
        @Max(value = 20, message = "Số lượng câu hỏi tối đa là 20")
        Integer questionCount,

        @Pattern(regexp = "EASY|MEDIUM|HARD|MIXED", message = "Độ khó phải là EASY, MEDIUM, HARD hoặc MIXED")
        String difficulty
) {}
