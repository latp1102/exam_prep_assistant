package com.examprep.dto.request;

import com.examprep.entity.Question;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateExamRequest(
        @NotNull(message = "subjectId không được để trống")
        Long subjectId,

        Long chapterId,

        @Size(max = 200, message = "Tiêu đề tối đa 200 ký tự")
        String title,

        @NotNull(message = "Số lượng câu hỏi không được để trống")
        @Min(value = 1, message = "Số câu tối thiểu là 1")
        @Max(value = 100, message = "Số câu tối đa là 100")
        Integer questionCount,

        Question.Difficulty difficulty,

        @NotNull(message = "Thời gian làm bài không được để trống")
        @Min(value = 1, message = "Thời gian tối thiểu 1 phút")
        @Max(value = 180, message = "Thời gian tối đa 180 phút")
        Integer durationMinutes
) {}
