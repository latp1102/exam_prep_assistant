package com.examprep.service;

import com.examprep.exception.BusinessException;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class FacebookIdentityService {

    @Value("${app.facebook.app-id:}")
    private String appId;

    @Value("${app.facebook.app-secret:}")
    private String appSecret;

    @Value("${app.facebook.graph-version:v27.0}")
    private String graphVersion;

    private final RestTemplate restTemplate = new RestTemplate();

    public FacebookProfile verify(String accessToken) {
        if (appId.isBlank() || appSecret.isBlank()) {
            throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE, "FACEBOOK_LOGIN_NOT_CONFIGURED",
                    "Đăng nhập Facebook chưa được cấu hình");
        }

        JsonNode debugData;
        try {
            String appAccessToken = appId + "|" + appSecret;
            var debugUri = UriComponentsBuilder
                    .fromHttpUrl("https://graph.facebook.com/" + graphVersion + "/debug_token")
                    .queryParam("input_token", accessToken)
                    .queryParam("access_token", appAccessToken)
                    .build().encode().toUri();
            JsonNode debugResponse = restTemplate.getForObject(debugUri, JsonNode.class);
            debugData = debugResponse == null ? null : debugResponse.path("data");
        } catch (RestClientException exception) {
            throw invalidToken();
        }

        if (debugData == null
                || !debugData.path("is_valid").asBoolean(false)
                || !appId.equals(debugData.path("app_id").asText())
                || debugData.path("user_id").asText().isBlank()) {
            throw invalidToken();
        }

        JsonNode profile;
        try {
            var profileUri = UriComponentsBuilder
                    .fromHttpUrl("https://graph.facebook.com/" + graphVersion + "/me")
                    .queryParam("fields", "id,name,email")
                    .queryParam("access_token", accessToken)
                    .build().encode().toUri();
            profile = restTemplate.getForObject(profileUri, JsonNode.class);
        } catch (RestClientException exception) {
            throw invalidToken();
        }

        if (profile == null || !debugData.path("user_id").asText().equals(profile.path("id").asText())) {
            throw invalidToken();
        }
        String email = profile.path("email").asText();
        if (email.isBlank()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "FACEBOOK_EMAIL_UNAVAILABLE",
                    "Facebook không cung cấp email cho tài khoản này. Hãy đăng nhập bằng Google hoặc email và mật khẩu.");
        }

        return new FacebookProfile(email, profile.path("name").asText());
    }

    private BusinessException invalidToken() {
        return new BusinessException(HttpStatus.UNAUTHORIZED, "INVALID_FACEBOOK_TOKEN",
                "Facebook token không hợp lệ hoặc đã hết hạn");
    }

    public record FacebookProfile(String email, String fullName) {
    }
}
