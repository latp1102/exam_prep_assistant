package com.examprep.service.impl;

import com.examprep.dto.request.UpdateUserStatusRequest;
import com.examprep.dto.response.AdminDashboardResponse;
import com.examprep.dto.response.AuditLogResponse;
import com.examprep.dto.response.PageResponse;
import com.examprep.dto.response.UserResponse;
import com.examprep.entity.AuditLog;
import com.examprep.entity.User;
import com.examprep.exception.BadRequestException;
import com.examprep.exception.ResourceNotFoundException;
import com.examprep.repository.AuditLogRepository;
import com.examprep.repository.RefreshTokenRepository;
import com.examprep.repository.UserRepository;
import com.examprep.service.AdminService;
import com.examprep.service.AuditLogService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final AuditLogRepository auditLogRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final AuditLogService auditLogService;

    public AdminServiceImpl(UserRepository userRepository,
                            AuditLogRepository auditLogRepository,
                            RefreshTokenRepository refreshTokenRepository,
                            AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.auditLogRepository = auditLogRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public AdminDashboardResponse getDashboard() {
        LocalDateTime sevenDaysAgo = LocalDateTime.now(ZoneOffset.UTC).minusDays(7);
        var recentLogs = auditLogRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(0, 8))
                .map(AuditLogResponse::from)
                .getContent();
        return new AdminDashboardResponse(
                userRepository.count(),
                userRepository.countByStatus(User.Status.ACTIVE),
                userRepository.countByStatus(User.Status.LOCKED),
                userRepository.countByRole(User.Role.ADMIN),
                userRepository.countByCreatedAtAfter(sevenDaysAgo),
                recentLogs
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getUsers(String query, User.Status status, User.Role role, int page, int size) {
        Page<User> users = userRepository.searchForAdmin(
                query == null || query.isBlank() ? null : query.trim(),
                status,
                role,
                pageRequest(page, size));
        return PageResponse.from(users.map(UserResponse::from));
    }

    @Override
    @Transactional
    public UserResponse updateUserStatus(Long actorId, Long targetId, UpdateUserStatusRequest request) {
        if (actorId.equals(targetId)) {
            throw new BadRequestException("Không thể thay đổi trạng thái tài khoản của chính mình");
        }
        User user = userRepository.findById(targetId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));
        if (user.getRole() == User.Role.ADMIN) {
            throw new BadRequestException("Không thể thay đổi trạng thái tài khoản quản trị");
        }
        if (user.getStatus() == request.status()) {
            return UserResponse.from(user);
        }

        User.Status oldStatus = user.getStatus();
        user.setStatus(request.status());
        User saved = userRepository.save(user);
        refreshTokenRepository.revokeAllByUserId(saved.getId());

        User actor = userRepository.findById(actorId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản quản trị"));
        String action = request.status() == User.Status.LOCKED ? "USER_LOCKED" : "USER_UNLOCKED";
        auditLogService.record(actor.getId(), actor.getEmail(), action, "USER", saved.getId(),
                "Trạng thái đổi từ " + oldStatus + " thành " + request.status());
        return UserResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AuditLogResponse> getAuditLogs(int page, int size) {
        Page<AuditLog> logs = auditLogRepository.findAllByOrderByCreatedAtDesc(pageRequest(page, size));
        return PageResponse.from(logs.map(AuditLogResponse::from));
    }

    private PageRequest pageRequest(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new BadRequestException("Số trang phải >= 0 và kích thước trang từ 1 đến 100");
        }
        return PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
    }
}
