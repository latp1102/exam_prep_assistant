package com.examprep.config;

import com.examprep.entity.User;
import com.examprep.repository.UserRepository;
import com.examprep.service.DefaultCurriculumSeeder;
import com.examprep.service.DefaultSubjectSeeder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Locale;

@Component
public class AdminAccountInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final DefaultSubjectSeeder defaultSubjectSeeder;
    private final DefaultCurriculumSeeder defaultCurriculumSeeder;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;
    private final String fullName;

    public AdminAccountInitializer(UserRepository userRepository,
                                   DefaultSubjectSeeder defaultSubjectSeeder,
                                   DefaultCurriculumSeeder defaultCurriculumSeeder,
                                   PasswordEncoder passwordEncoder,
                                   @Value("${app.bootstrap-admin.email:}") String email,
                                   @Value("${app.bootstrap-admin.password:}") String password,
                                   @Value("${app.bootstrap-admin.full-name:Administrator}") String fullName) {
        this.userRepository = userRepository;
        this.defaultSubjectSeeder = defaultSubjectSeeder;
        this.defaultCurriculumSeeder = defaultCurriculumSeeder;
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
        User admin = userRepository.findByEmail(normalizedEmail).orElseGet(() -> {
            User newAdmin = new User();
            newAdmin.setEmail(normalizedEmail);
            newAdmin.setFullName(StringUtils.hasText(fullName) ? fullName.trim() : "Administrator");
            newAdmin.setPasswordHash(passwordEncoder.encode(password));
            newAdmin.setRole(User.Role.ADMIN);
            newAdmin.setStatus(User.Status.ACTIVE);
            return userRepository.save(newAdmin);
        });
        if (admin.getRole() != User.Role.ADMIN) {
            throw new IllegalStateException(
                    "The configured bootstrap admin email belongs to a non-admin account");
        }
        defaultSubjectSeeder.seedIfEmpty(admin);
        defaultCurriculumSeeder.seedForUser(admin);
    }
}
