package com.examprep.integration.ai;

import com.examprep.config.AiProperties;
import com.examprep.entity.AICallLog;
import com.examprep.entity.User;
import com.examprep.exception.AIServiceException;
import com.examprep.repository.AICallLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class AiGatewayTest {

    @Mock private GeminiAiClient geminiAiClient;
    @Mock private OpenAiClient openAiClient;
    @Mock private AICallLogRepository aiCallLogRepository;

    private AiProperties aiProperties;
    private AiGateway aiGateway;

    @BeforeEach
    void setUp() {
        aiProperties = new AiProperties();
        aiGateway = new AiGateway(geminiAiClient, openAiClient, aiProperties, aiCallLogRepository);
    }

    @Test
    void reportsMissingApiKeyWithoutCallingProvider() {
        AIServiceException exception = assertThrows(AIServiceException.class,
                () -> aiGateway.executeWithRetryAndLog(
                        new User(), AICallLog.CallType.CHAT, "system", "question"));

        assertEquals("AI_NOT_CONFIGURED", exception.getErrorCode());
        assertTrue(exception.getMessage().contains("AI_API_KEY"));
        verifyNoInteractions(geminiAiClient, openAiClient, aiCallLogRepository);
    }
}
