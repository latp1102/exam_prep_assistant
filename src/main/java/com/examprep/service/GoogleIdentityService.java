package com.examprep.service;

import com.examprep.exception.BusinessException;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Service
public class GoogleIdentityService {

    private static final String TOKEN_INFO_URL = "https://oauth2.googleapis.com/tokeninfo?id_token={idToken}";

    @Value("${app.google.client-id:}")
    private String clientId;

    private final RestTemplate restTemplate = new RestTemplate();

    public GoogleProfile verify(String credential) {
        if (clientId.isBlank()) {
            throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE, "GOOGLE_LOGIN_NOT_CONFIGURED",
                    "Đăng nhập Google chưa được cấu hình");
        }

        JsonNode claims;
        try {
            claims = restTemplate.getForObject(TOKEN_INFO_URL, JsonNode.class, credential);
        } catch (RestClientException exception) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "INVALID_GOOGLE_TOKEN",
                    "Google token không hợp lệ hoặc đã hết hạn");
        }

        if (claims == null
                || !clientId.equals(claims.path("aud").asText())
                || !("accounts.google.com".equals(claims.path("iss").asText())
                    || "https://accounts.google.com".equals(claims.path("iss").asText()))
                || claims.path("exp").asLong(0) <= System.currentTimeMillis() / 1000
                || !claims.path("email_verified").asBoolean(false)
                || claims.path("email").asText().isBlank()
                || claims.path("sub").asText().isBlank()) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "INVALID_GOOGLE_TOKEN",
                    "Google token không hợp lệ hoặc đã hết hạn");
        }

        return new GoogleProfile(claims.path("email").asText(), claims.path("name").asText());
    }

    public record GoogleProfile(String email, String fullName) {
    }
}
