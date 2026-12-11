package com.examprep.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChapterRequest(
        @NotNull(message = "subjectId không được để trống")
        Long subjectId,

        @NotBlank(message = "Tên chương không được để trống")
        @Size(max = 150, message = "Tên chương tối đa 150 ký tự")
        String name,

        @Size(max = 2000, message = "Mô tả tối đa 2000 ký tự")
        String description,

        @Min(value = 0, message = "Thứ tự chương phải >= 0")
        Integer orderIndex
) {}
