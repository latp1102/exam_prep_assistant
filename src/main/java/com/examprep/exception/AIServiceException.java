package com.examprep.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
public class AIServiceException extends BusinessException {
    public AIServiceException(String message) {
        super(HttpStatus.SERVICE_UNAVAILABLE, "AI_UNAVAILABLE", message);
    }

    public AIServiceException(HttpStatus status, String errorCode, String message) {
        super(status, errorCode, message);
    }
}
