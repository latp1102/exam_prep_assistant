package com.examprep.service.impl;

import com.examprep.dto.request.LoginRequest;
import com.examprep.dto.request.RefreshTokenRequest;
import com.examprep.dto.request.RegisterRequest;
import com.examprep.dto.response.AuthResponse;
import com.examprep.dto.response.UserResponse;
import com.examprep.entity.RefreshToken;
import com.examprep.entity.User;
import com.examprep.exception.BadRequestException;
import com.examprep.exception.BusinessException;
import com.examprep.exception.ResourceAlreadyExistsException;
import com.examprep.repository.RefreshTokenRepository;
import com.examprep.repository.UserRepository;
import com.examprep.security.JwtTokenProvider;
import com.examprep.service.AuthService;
import com.examprep.service.AuditLogService;
import com.examprep.service.DefaultCurriculumSeeder;
import com.examprep.service.DefaultQuestionSeeder;
import com.examprep.service.DefaultSubjectSeeder;
import com.examprep.service.GoogleIdentityService;
import com.examprep.service.FacebookIdentityService;
import com.examprep.util.RateLimiterService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Locale;
import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuditLogService auditLogService;
    private final RateLimiterService rateLimiterService;
    private final DefaultSubjectSeeder defaultSubjectSeeder;
    private final DefaultCurriculumSeeder defaultCurriculumSeeder;
    private final DefaultQuestionSeeder defaultQuestionSeeder;
    private final GoogleIdentityService googleIdentityService;
    private final FacebookIdentityService facebookIdentityService;

    public AuthServiceImpl(UserRepository userRepository,
                           RefreshTokenRepository refreshTokenRepository,
                           PasswordEncoder passwordEncoder,
                           JwtTokenProvider jwtTokenProvider,
                           AuditLogService auditLogService,
                           RateLimiterService rateLimiterService,
                           DefaultSubjectSeeder defaultSubjectSeeder,
                           DefaultCurriculumSeeder defaultCurriculumSeeder,
                           DefaultQuestionSeeder defaultQuestionSeeder,
                           GoogleIdentityService googleIdentityService,
                           FacebookIdentityService facebookIdentityService) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.auditLogService = auditLogService;
        this.rateLimiterService = rateLimiterService;
        this.defaultSubjectSeeder = defaultSubjectSeeder;
        this.defaultCurriculumSeeder = defaultCurriculumSeeder;
        this.defaultQuestionSeeder = defaultQuestionSeeder;
        this.googleIdentityService = googleIdentityService;
        this.facebookIdentityService = facebookIdentityService;
    }

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        rateLimiterService.checkLimit("register:" + email, 10, 60_000L,
                "Bạn thao tác quá nhanh, vui lòng thử lại sau ít phút");

        if (!request.password().equals(request.confirmPassword())) {
            throw new BadRequestException("Xác nhận mật khẩu không khớp");
        }
        if (userRepository.existsByEmail(email)) {
            throw new ResourceAlreadyExistsException("EMAIL_ALREADY_EXISTS", "Email đã được sử dụng");
        }

        User user = new User();
        user.setEmail(email);
        user.setFullName(request.fullName().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(User.Role.STUDENT);
        user.setStatus(User.Status.ACTIVE);

        User saved = userRepository.save(user);
        defaultSubjectSeeder.seedIfEmpty(saved);
        defaultCurriculumSeeder.seedForUser(saved);
        defaultQuestionSeeder.seedForUser(saved);
        auditLogService.record(saved.getId(), saved.getEmail(), "USER_REGISTERED", "USER", saved.getId(),
                "Tài khoản mới được đăng ký");
        log.info("Registered new user id={}", saved.getId());
        return UserResponse.from(saved);
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        rateLimiterService.checkLimit("login:" + email, 15, 60_000L,
                "Quá nhiều lần đăng nhập, vui lòng thử lại sau 1 phút");

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED,
                        "INVALID_CREDENTIALS", "Email hoặc mật khẩu không chính xác"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED,
                    "INVALID_CREDENTIALS", "Email hoặc mật khẩu không chính xác");
        }

        if (user.getStatus() == User.Status.LOCKED) {
            throw new BusinessException(HttpStatus.FORBIDDEN,
                    "ACCOUNT_LOCKED", "Tài khoản của bạn đã bị khóa");
        }

        AuthResponse response = issueTokensAndPersist(user);
        auditLogService.record(user.getId(), user.getEmail(), "USER_LOGIN", "USER", user.getId(),
                "Đăng nhập thành công");
        return response;
    }

    @Override
    @Transactional
    public AuthResponse loginWithGoogle(String credential) {
        GoogleIdentityService.GoogleProfile profile = googleIdentityService.verify(credential);
        String email = profile.email().trim().toLowerCase(Locale.ROOT);
        rateLimiterService.checkLimit("google-login:" + email, 15, 60_000L,
                "Bạn thao tác quá nhanh, vui lòng thử lại sau ít phút");

        User user = userRepository.findByEmail(email).orElseGet(() -> {
            User newUser = new User();
            newUser.setEmail(email);
            newUser.setFullName(profile.fullName().isBlank() ? email : profile.fullName());
            newUser.setPasswordHash(passwordEncoder.encode(UUID.randomUUID().toString()));
            newUser.setRole(User.Role.STUDENT);
            newUser.setStatus(User.Status.ACTIVE);

            User saved = userRepository.save(newUser);
            defaultSubjectSeeder.seedIfEmpty(saved);
            defaultCurriculumSeeder.seedForUser(saved);
            defaultQuestionSeeder.seedForUser(saved);
            auditLogService.record(saved.getId(), saved.getEmail(), "USER_REGISTERED", "USER", saved.getId(),
                    "Tài khoản được tạo bằng Google");
            log.info("Registered Google user id={}", saved.getId());
            return saved;
        });

        if (user.getStatus() == User.Status.LOCKED) {
            throw new BusinessException(HttpStatus.FORBIDDEN,
                    "ACCOUNT_LOCKED", "Tài khoản của bạn đã bị khóa");
        }

        AuthResponse response = issueTokensAndPersist(user);
        auditLogService.record(user.getId(), user.getEmail(), "USER_LOGIN", "USER", user.getId(),
                "Đăng nhập bằng Google thành công");
        return response;
    }

    @Override
    @Transactional
    public AuthResponse loginWithFacebook(String accessToken) {
        FacebookIdentityService.FacebookProfile profile = facebookIdentityService.verify(accessToken);
        String email = profile.email().trim().toLowerCase(Locale.ROOT);
        rateLimiterService.checkLimit("facebook-login:" + email, 15, 60_000L,
                "Bạn thao tác quá nhanh, vui lòng thử lại sau ít phút");

        User user = userRepository.findByEmail(email).orElseGet(() -> {
            User newUser = new User();
            newUser.setEmail(email);
            newUser.setFullName(profile.fullName().isBlank() ? email : profile.fullName());
            newUser.setPasswordHash(passwordEncoder.encode(UUID.randomUUID().toString()));
            newUser.setRole(User.Role.STUDENT);
            newUser.setStatus(User.Status.ACTIVE);

            User saved = userRepository.save(newUser);
            defaultSubjectSeeder.seedIfEmpty(saved);
            defaultCurriculumSeeder.seedForUser(saved);
            defaultQuestionSeeder.seedForUser(saved);
            auditLogService.record(saved.getId(), saved.getEmail(), "USER_REGISTERED", "USER", saved.getId(),
                    "Tài khoản được tạo bằng Facebook");
            log.info("Registered Facebook user id={}", saved.getId());
            return saved;
        });

        if (user.getStatus() == User.Status.LOCKED) {
            throw new BusinessException(HttpStatus.FORBIDDEN,
                    "ACCOUNT_LOCKED", "Tài khoản của bạn đã bị khóa");
        }

        AuthResponse response = issueTokensAndPersist(user);
        auditLogService.record(user.getId(), user.getEmail(), "USER_LOGIN", "USER", user.getId(),
                "Đăng nhập bằng Facebook thành công");
        return response;
    }

    @Override
    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        String rawToken = request.refreshToken();
        if (!jwtTokenProvider.validateToken(rawToken, "refresh")) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED,
                    "INVALID_REFRESH_TOKEN", "Refresh token không hợp lệ hoặc đã hết hạn");
        }

        String hash = JwtTokenProvider.hashToken(rawToken);
        RefreshToken existing = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED,
                        "INVALID_REFRESH_TOKEN", "Refresh token không tồn tại"));

        if (existing.isRevoked() || existing.getExpiresAt().isBefore(LocalDateTime.now(ZoneOffset.UTC))) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED,
                    "INVALID_REFRESH_TOKEN", "Refresh token đã bị thu hồi hoặc hết hạn");
        }

        User user = existing.getUser();
        if (user.getStatus() == User.Status.LOCKED) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "ACCOUNT_LOCKED", "Tài khoản đã bị khóa");
        }

        existing.setRevoked(true);
        refreshTokenRepository.save(existing);

        return issueTokensAndPersist(user);
    }

    @Override
    @Transactional
    public void logout(RefreshTokenRequest request) {
        String hash = JwtTokenProvider.hashToken(request.refreshToken());
        refreshTokenRepository.findByTokenHash(hash).ifPresent(rt -> {
            rt.setRevoked(true);
            refreshTokenRepository.save(rt);
            User user = rt.getUser();
            auditLogService.record(user.getId(), user.getEmail(), "USER_LOGOUT", "USER", user.getId(),
                    "Đăng xuất thành công");
        });
    }

    private AuthResponse issueTokensAndPersist(User user) {
        String accessToken = jwtTokenProvider.generateAccessToken(user);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user);

        RefreshToken entity = new RefreshToken();
        entity.setUser(user);
        entity.setTokenHash(JwtTokenProvider.hashToken(refreshToken));
        entity.setExpiresAt(LocalDateTime.now(ZoneOffset.UTC)
                .plusSeconds(jwtTokenProvider.getRefreshExpirationMs() / 1000));
        entity.setRevoked(false);
        refreshTokenRepository.save(entity);

        return new AuthResponse(accessToken, refreshToken, UserResponse.from(user));
    }
}
