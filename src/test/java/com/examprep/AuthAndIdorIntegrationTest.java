package com.examprep;

import com.examprep.dto.request.LoginRequest;
import com.examprep.dto.request.RefreshTokenRequest;
import com.examprep.dto.request.RegisterRequest;
import com.examprep.dto.request.SubjectRequest;
import com.examprep.entity.User;
import com.examprep.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthAndIdorIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;

    @Test
    void authLifecycleAndIdorIsolation() throws Exception {
        // 1. Register User A
        RegisterRequest regA = new RegisterRequest("usera@test.com", "Nguyễn Văn A", "Pass1234", "Pass1234");
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(regA)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.password").doesNotExist())
                .andExpect(jsonPath("$.data.passwordHash").doesNotExist());

        User savedA = userRepository.findByEmail("usera@test.com").orElseThrow();
        assertNotEquals("Pass1234", savedA.getPasswordHash());
        assertTrue(savedA.getPasswordHash().startsWith("$2"));

        // 2. Duplicate email -> 409
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(regA)))
                .andExpect(status().isConflict());

        // 3. Unauthenticated request -> 401
        mockMvc.perform(get("/api/v1/subjects"))
                .andExpect(status().isUnauthorized());

        // 4. Wrong password -> 401
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("usera@test.com", "WrongPass1"))))
                .andExpect(status().isUnauthorized());

        // 5. Login User A
        MvcResult loginResA = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("usera@test.com", "Pass1234"))))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode loginJsonA = objectMapper.readTree(loginResA.getResponse().getContentAsString(StandardCharsets.UTF_8));
        String accessA = loginJsonA.path("data").path("accessToken").asText();
        String refreshA = loginJsonA.path("data").path("refreshToken").asText();

        // 6. Refresh token rotation
        MvcResult refreshRes = mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RefreshTokenRequest(refreshA))))
                .andExpect(status().isOk())
                .andReturn();
        String refreshA2 = objectMapper.readTree(refreshRes.getResponse().getContentAsString(StandardCharsets.UTF_8))
                .path("data").path("refreshToken").asText();
        assertNotEquals(refreshA, refreshA2);

        // Reusing old refresh token -> 401
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RefreshTokenRequest(refreshA))))
                .andExpect(status().isUnauthorized());

        // 7. User A creates a subject
        MvcResult subRes = mockMvc.perform(post("/api/v1/subjects")
                        .header("Authorization", "Bearer " + accessA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SubjectRequest("Cơ sở dữ liệu", "Môn CSDL"))))
                .andExpect(status().isCreated())
                .andReturn();
        long subjectIdA = objectMapper.readTree(subRes.getResponse().getContentAsString(StandardCharsets.UTF_8))
                .path("data").path("id").asLong();

        // 8. Register & login User B -> IDOR check on User A's subject
        RegisterRequest regB = new RegisterRequest("userb@test.com", "Trần Thị B", "Pass1234", "Pass1234");
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(regB)))
                .andExpect(status().isCreated());

        MvcResult loginResB = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("userb@test.com", "Pass1234"))))
                .andExpect(status().isOk())
                .andReturn();
        String accessB = objectMapper.readTree(loginResB.getResponse().getContentAsString(StandardCharsets.UTF_8))
                .path("data").path("accessToken").asText();

        mockMvc.perform(get("/api/v1/subjects/" + subjectIdA)
                        .header("Authorization", "Bearer " + accessB))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/v1/subjects/" + subjectIdA)
                        .header("Authorization", "Bearer " + accessB))
                .andExpect(status().isNotFound());

        // 9. Logout revokes refresh token
        mockMvc.perform(post("/api/v1/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RefreshTokenRequest(refreshA2))))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RefreshTokenRequest(refreshA2))))
                .andExpect(status().isUnauthorized());
    }
}
