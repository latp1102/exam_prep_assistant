package com.examprep.integration.ai;

public class AiProviderCallException extends RuntimeException {
    private final int httpStatus;
    private final boolean timeout;
    private final boolean quotaExceeded;

    public AiProviderCallException(String message, int httpStatus, boolean timeout, boolean quotaExceeded, Throwable cause) {
        super(message, cause);
        this.httpStatus = httpStatus;
        this.timeout = timeout;
        this.quotaExceeded = quotaExceeded;
    }

    public int getHttpStatus() { return httpStatus; }
    public boolean isTimeout() { return timeout; }
    public boolean isQuotaExceeded() { return quotaExceeded; }
}
