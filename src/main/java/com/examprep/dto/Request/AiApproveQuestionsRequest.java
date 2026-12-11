package com.examprep.dto.request;

import com.examprep.entity.Question;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record AiApproveQuestionsRequest(
        @NotNull(message = "subjectId không được để trống")
        Long subjectId,

        @NotNull(message = "materialId không được để trống")
        Long materialId,

        Long chapterId,

        @NotEmpty(message = "Phải chọn ít nhất 1 câu hỏi để lưu")
        @Valid
        List<ApprovedQuestionItem> questions
) {
    public record ApprovedQuestionItem(
            @NotBlank(message = "Nội dung câu hỏi không được để trống")
            String content,

            String explanation,

            @NotNull(message = "Độ khó không được để trống")
            Question.Difficulty difficulty,

            @NotEmpty(message = "Danh sách phương án không được để trống")
            @Size(min = 2, max = 6, message = "Mỗi câu hỏi phải có từ 2 đến 6 phương án")
            @Valid
            List<QuestionRequest.QuestionOptionRequest> options
    ) {}
}
