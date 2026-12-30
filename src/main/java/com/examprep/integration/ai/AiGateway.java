package com.examprep.integration.ai;

import com.examprep.config.AiProperties;
import com.examprep.entity.AICallLog;
import com.examprep.entity.User;
import com.examprep.exception.AIServiceException;
import com.examprep.exception.BusinessException;
import com.examprep.repository.AICallLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Component
public class AiGateway {

    private static final Logger log = LoggerFactory.getLogger(AiGateway.class);

    private final GeminiAiClient geminiAiClient;
    private final OpenAiClient openAiClient;
    private final AiProperties aiProperties;
    private final AICallLogRepository aiCallLogRepository;
    private final TransactionTemplate requiresNewTx;

    public AiGateway(GeminiAiClient geminiAiClient,
                     OpenAiClient openAiClient,
                     AiProperties aiProperties,
                     AICallLogRepository aiCallLogRepository,
                     PlatformTransactionManager transactionManager) {
        this.geminiAiClient = geminiAiClient;
        this.openAiClient = openAiClient;
        this.aiProperties = aiProperties;
        this.aiCallLogRepository = aiCallLogRepository;
        this.requiresNewTx = new TransactionTemplate(transactionManager);
        this.requiresNewTx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    public AiRawResponse executeWithRetryAndLog(User user,
                                                AICallLog.CallType callType,
                                                String systemPrompt,
                                                String userPrompt) {
        LocalDateTime startOfDay = LocalDateTime.now(ZoneOffset.UTC).toLocalDate().atStartOfDay();
        long callsToday = aiCallLogRepository.countCallsSince(user.getId(), startOfDay);
        if (callsToday >= aiProperties.getDailyLimitPerUser()) {
            throw new BusinessException(HttpStatus.TOO_MANY_REQUESTS, "RATE_LIMIT_EXCEEDED",
                    "Bạn đã đạt giới hạn số lần gọi AI trong ngày (" + aiProperties.getDailyLimitPerUser() + " lượt)");
        }

        AiClient client = "openai".equalsIgnoreCase(aiProperties.getProvider())
                ? openAiClient
                : geminiAiClient;

        int maxAttempts = Math.max(1, aiProperties.getMaxRetries() + 1);
        long startNs = System.nanoTime();
        AiProviderCallException lastEx = null;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                AiRawResponse raw = client.call(systemPrompt, userPrompt);
                int latencyMs = (int) ((System.nanoTime() - startNs) / 1_000_000);
                saveLog(user, callType, raw.model(), AICallLog.CallStatus.SUCCESS, latencyMs,
                        raw.promptTokens(), raw.completionTokens(), null);
                return raw;
            } catch (AiProviderCallException ex) {
                lastEx = ex;
                log.warn("AI call attempt {}/{} failed (status={}): {}", attempt, maxAttempts, ex.getHttpStatus(), ex.getMessage());
                if (ex.isQuotaExceeded() || ex.getHttpStatus() == 400 || ex.getHttpStatus() == 401 || attempt == maxAttempts) {
                    break;
                }
                try {
                    Thread.sleep(500L * attempt);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }

        int latencyMs = (int) ((System.nanoTime() - startNs) / 1_000_000);
        AICallLog.CallStatus logStatus = AICallLog.CallStatus.ERROR;
        if (lastEx != null) {
            if (lastEx.isTimeout()) logStatus = AICallLog.CallStatus.TIMEOUT;
            else if (lastEx.isQuotaExceeded()) logStatus = AICallLog.CallStatus.QUOTA_EXCEEDED;
        }
        saveLog(user, callType, aiProperties.getModel(), logStatus, latencyMs, null, null,
                lastEx != null ? truncate(lastEx.getMessage(), 490) : "Unknown AI error");

        throw new AIServiceException(HttpStatus.SERVICE_UNAVAILABLE, "AI_UNAVAILABLE",
                "Dịch vụ AI tạm thời không khả dụng. Vui lòng thử lại sau hoặc nhập câu hỏi thủ công.");
    }

    private void saveLog(User user,
                         AICallLog.CallType type,
                         String model,
                         AICallLog.CallStatus status,
                         int latencyMs,
                         Integer promptTokens,
                         Integer completionTokens,
                         String errorMessage) {
        AICallLog entry = new AICallLog();
        entry.setUser(user);
        entry.setType(type);
        entry.setModel(model);
        entry.setStatus(status);
        entry.setLatencyMs(latencyMs);
        entry.setPromptTokens(promptTokens);
        entry.setCompletionTokens(completionTokens);
        entry.setErrorMessage(errorMessage);
        requiresNewTx.executeWithoutResult(tx -> aiCallLogRepository.save(entry));
    }

    private String truncate(String s, int maxLen) {
        if (s == null) return null;
        return s.length() <= maxLen ? s : s.substring(0, maxLen);
    }
}
