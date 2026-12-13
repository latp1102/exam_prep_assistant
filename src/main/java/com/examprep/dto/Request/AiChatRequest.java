package com.examprep.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record AiChatRequest(
        @NotEmpty(message = "Hội thoại không được để trống")
        @Size(max = 12, message = "Chỉ gửi tối đa 12 lượt hội thoại gần nhất")
        List<@Valid Message> messages
) {
    public record Message(
            @NotBlank
            @Pattern(regexp = "user|assistant", message = "Vai trò hội thoại không hợp lệ")
            String role,

            @NotBlank(message = "Nội dung tin nhắn không được để trống")
            @Size(max = 4000, message = "Nội dung hội thoại tối đa 4000 ký tự mỗi tin")
            String content
    ) {}
}
