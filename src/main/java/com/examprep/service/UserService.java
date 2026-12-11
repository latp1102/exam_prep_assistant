package com.examprep.service;

import com.examprep.dto.request.ChangePasswordRequest;
import com.examprep.dto.request.UpdateProfileRequest;
import com.examprep.dto.response.UserResponse;

public interface UserService {
    UserResponse getCurrentProfile(Long userId);
    UserResponse updateProfile(Long userId, UpdateProfileRequest request);
    void changePassword(Long userId, ChangePasswordRequest request);
}
