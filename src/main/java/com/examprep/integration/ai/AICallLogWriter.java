package com.examprep.integration.ai;

import com.examprep.entity.AICallLog;
import com.examprep.repository.AICallLogRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class AICallLogWriter {

    private final AICallLogRepository aiCallLogRepository;

    public AICallLogWriter(AICallLogRepository aiCallLogRepository) {
        this.aiCallLogRepository = aiCallLogRepository;
    }

    public long countCallsSince(Long userId, LocalDateTime since) {
        return aiCallLogRepository.countCallsSince(userId, since);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void save(AICallLog entry) {
        aiCallLogRepository.saveAndFlush(entry);
    }
}
