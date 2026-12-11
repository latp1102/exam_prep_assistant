package com.examprep.config;

import com.examprep.repository.UserRepository;
import com.examprep.service.DefaultCurriculumSeeder;
import com.examprep.service.DefaultQuestionSeeder;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DefaultCurriculumInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final DefaultCurriculumSeeder defaultCurriculumSeeder;
    private final DefaultQuestionSeeder defaultQuestionSeeder;

    public DefaultCurriculumInitializer(UserRepository userRepository,
                                        DefaultCurriculumSeeder defaultCurriculumSeeder,
                                        DefaultQuestionSeeder defaultQuestionSeeder) {
        this.userRepository = userRepository;
        this.defaultCurriculumSeeder = defaultCurriculumSeeder;
        this.defaultQuestionSeeder = defaultQuestionSeeder;
    }

    @Override
    public void run(String... args) {
        userRepository.findAll().forEach(user -> {
            defaultCurriculumSeeder.seedForUser(user);
            defaultQuestionSeeder.seedForUser(user);
        });
    }
}
