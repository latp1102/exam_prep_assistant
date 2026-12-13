package com.examprep.dto.request;

import com.examprep.entity.User;
import jakarta.validation.constraints.NotNull;

public record UpdateUserStatusRequest(
        @NotNull(message = "Trạng thái tài khoản không được để trống")
        User.Status status
) {}
