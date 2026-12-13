package com.examprep.service;

import com.examprep.dto.request.UpdateUserStatusRequest;
import com.examprep.dto.response.AdminDashboardResponse;
import com.examprep.dto.response.AuditLogResponse;
import com.examprep.dto.response.PageResponse;
import com.examprep.dto.response.UserResponse;
import com.examprep.entity.User;

public interface AdminService {
    AdminDashboardResponse getDashboard();
    PageResponse<UserResponse> getUsers(String query, User.Status status, User.Role role, int page, int size);
    UserResponse updateUserStatus(Long actorId, Long targetId, UpdateUserStatusRequest request);
    PageResponse<AuditLogResponse> getAuditLogs(int page, int size);
}
