package com.examprep.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LessonRequest(
        @NotNull(message = "chapterId không được để trống")
        Long chapterId,

        @NotBlank(message = "Tên bài học không được để trống")
        @Size(max = 150, message = "Tên bài học tối đa 150 ký tự")
        String name,

        @NotBlank(message = "Mục tiêu học tập không được để trống")
        @Size(max = 50000, message = "Mục tiêu học tập tối đa 50000 ký tự")
        String learningObjective,

        @Size(max = 2048, message = "Đường dẫn video tối đa 2048 ký tự")
        String videoUrl,

        @Size(max = 100000, message = "Nội dung bài học tối đa 100000 ký tự")
        String content,

        @Min(value = 0, message = "Thứ tự bài học phải >= 0")
        Integer orderIndex
) {
}
