package com.examprep.integration.ai;

import com.examprep.config.AiProperties;
import com.examprep.entity.AICallLog;
import com.examprep.entity.User;
import com.examprep.exception.BusinessException;
import com.examprep.repository.AICallLogRepository;
import org.springframework.transaction.PlatformTransactionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiGatewayTest {

    @Mock private GeminiAiClient geminiAiClient;
    @Mock private OpenAiClient openAiClient;
    @Mock private AICallLogRepository aiCallLogRepository;
    @Mock private PlatformTransactionManager transactionManager;

    private AiProperties aiProperties;
    private AiGateway aiGateway;

    @BeforeEach
    void setUp() {
        aiProperties = new AiProperties();
        aiGateway = new AiGateway(geminiAiClient, openAiClient, aiProperties, aiCallLogRepository, transactionManager);
    }

    @Test
    void rejectsCallsWhenDailyLimitHasBeenReachedWithoutCallingProvider() {
        User user = new User();
        user.setId(42L);
        aiProperties.setDailyLimitPerUser(1);
        when(aiCallLogRepository.countCallsSince(eq(42L), any())).thenReturn(1L);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> aiGateway.executeWithRetryAndLog(
                        user, AICallLog.CallType.CHAT, "system", "question"));

        assertEquals("RATE_LIMIT_EXCEEDED", exception.getErrorCode());
        verify(aiCallLogRepository).countCallsSince(eq(42L), any());
        verifyNoInteractions(geminiAiClient, openAiClient, transactionManager);
    }
}
