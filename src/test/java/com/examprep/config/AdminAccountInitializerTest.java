package com.examprep.config;

import com.examprep.entity.User;
import com.examprep.repository.UserRepository;
import com.examprep.service.DefaultCurriculumSeeder;
import com.examprep.service.DefaultSubjectSeeder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AdminAccountInitializerTest {

    private UserRepository userRepository;
    private DefaultSubjectSeeder defaultSubjectSeeder;
    private DefaultCurriculumSeeder defaultCurriculumSeeder;
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        defaultSubjectSeeder = mock(DefaultSubjectSeeder.class);
        defaultCurriculumSeeder = mock(DefaultCurriculumSeeder.class);
        passwordEncoder = mock(PasswordEncoder.class);
    }

    @Test
    void run_createsAdminWithEncodedPassword() {
        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("strong-password")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        new AdminAccountInitializer(userRepository, defaultSubjectSeeder, defaultCurriculumSeeder,
                passwordEncoder, " Admin@Example.com ", "strong-password", " Admin ").run();

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();
        assertEquals("admin@example.com", saved.getEmail());
        assertEquals("Admin", saved.getFullName());
        assertEquals("encoded-password", saved.getPasswordHash());
        assertEquals(User.Role.ADMIN, saved.getRole());
        assertEquals(User.Status.ACTIVE, saved.getStatus());
        verify(defaultSubjectSeeder).seedIfEmpty(saved);
        verify(defaultCurriculumSeeder).seedForUser(saved);
    }

    @Test
    void runDoesNothingWhenBootstrapCredentialsAreUnset() {
        new AdminAccountInitializer(userRepository, defaultSubjectSeeder, defaultCurriculumSeeder, passwordEncoder,
                "", "", "Administrator").run();

        verifyNoInteractions(userRepository, defaultSubjectSeeder, defaultCurriculumSeeder, passwordEncoder);
    }

    @Test
    void runRejectsPartialBootstrapCredentials() {
        assertThrows(IllegalStateException.class,
                () -> new AdminAccountInitializer(userRepository, defaultSubjectSeeder, defaultCurriculumSeeder,
                        passwordEncoder, "admin@example.com", "", "Administrator").run());

        verifyNoInteractions(userRepository, defaultSubjectSeeder, defaultCurriculumSeeder, passwordEncoder);
    }

    @Test
    void runRejectsAnExistingNonAdminAccount() {
        User existing = new User();
        existing.setRole(User.Role.STUDENT);
        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(existing));

        assertThrows(IllegalStateException.class,
                () -> new AdminAccountInitializer(userRepository, defaultSubjectSeeder, defaultCurriculumSeeder,
                        passwordEncoder, "admin@example.com", "strong-password", "Administrator").run());

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(defaultSubjectSeeder, defaultCurriculumSeeder, passwordEncoder);
    }
}
