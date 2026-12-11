package com.examprep.config;

import com.examprep.entity.User;
import com.examprep.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Locale;

@Component
public class AdminAccountInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;
    private final String fullName;

    public AdminAccountInitializer(UserRepository userRepository,
                                   PasswordEncoder passwordEncoder,
                                   @Value("${app.bootstrap-admin.email:}") String email,
                                   @Value("${app.bootstrap-admin.password:}") String password,
                                   @Value("${app.bootstrap-admin.full-name:Administrator}") String fullName) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.password = password;
        this.fullName = fullName;
    }

    @Override
    public void run(String... args) {
        boolean hasEmail = StringUtils.hasText(email);
        boolean hasPassword = StringUtils.hasText(password);
        if (!hasEmail && !hasPassword) {
            return;
        }
        if (!hasEmail || !hasPassword) {
            throw new IllegalStateException(
                    "Both BOOTSTRAP_ADMIN_EMAIL and BOOTSTRAP_ADMIN_PASSWORD must be configured");
        }

        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        userRepository.findByEmail(normalizedEmail).ifPresentOrElse(user -> {
            if (user.getRole() != User.Role.ADMIN) {
                throw new IllegalStateException(
                        "The configured bootstrap admin email belongs to a non-admin account");
            }
        }, () -> {
            User admin = new User();
            admin.setEmail(normalizedEmail);
            admin.setFullName(StringUtils.hasText(fullName) ? fullName.trim() : "Administrator");
            admin.setPasswordHash(passwordEncoder.encode(password));
            admin.setRole(User.Role.ADMIN);
            admin.setStatus(User.Status.ACTIVE);
            userRepository.save(admin);
        });
    }
}
