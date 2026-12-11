package com.examprep.dto.response;

import com.examprep.entity.User;
import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String email,
        String fullName,
        User.Role role,
        User.Status status,
        LocalDateTime createdAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                user.getStatus(),
                user.getCreatedAt()
        );
    }
}
