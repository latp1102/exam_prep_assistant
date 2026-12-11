package com.examprep.dto.request;

import jakarta.validation.constraints.NotNull;

public record SaveExamAnswerRequest(
        @NotNull(message = "questionId không được để trống")
        Long questionId,

        Long selectedOptionId,

        Boolean flagged
) {}
