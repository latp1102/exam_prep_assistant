package com.examprep.controller;

import com.examprep.dto.request.ChangePasswordRequest;
import com.examprep.dto.request.UpdateProfileRequest;
import com.examprep.dto.response.ApiResponse;
import com.examprep.dto.response.UserResponse;
import com.examprep.security.SecurityUtils;
import com.examprep.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getMe() {
        return ResponseEntity.ok(ApiResponse.ok(userService.getCurrentProfile(SecurityUtils.getCurrentUserId())));
    }

    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> updateMe(@Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Cập nhật hồ sơ thành công",
                userService.updateProfile(SecurityUtils.getCurrentUserId(), request)));
    }

    @PutMapping("/me/password")
    public ResponseEntity<ApiResponse<Void>> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(SecurityUtils.getCurrentUserId(), request);
        return ResponseEntity.ok(ApiResponse.okMessage("Đổi mật khẩu thành công"));
    }
}
