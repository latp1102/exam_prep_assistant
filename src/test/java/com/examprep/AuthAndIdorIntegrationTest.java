package com.examprep;

import com.examprep.dto.request.LoginRequest;
import com.examprep.dto.request.RefreshTokenRequest;
import com.examprep.dto.request.RegisterRequest;
import com.examprep.dto.request.SubjectRequest;
import com.examprep.dto.request.CreateExamRequest;
import com.examprep.entity.Question;
import com.examprep.entity.User;
import com.examprep.repository.ChapterRepository;
import com.examprep.repository.LessonRepository;
import com.examprep.repository.QuestionRepository;
import com.examprep.repository.SubjectRepository;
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
    @Autowired private SubjectRepository subjectRepository;
    @Autowired private ChapterRepository chapterRepository;
    @Autowired private LessonRepository lessonRepository;
    @Autowired private QuestionRepository questionRepository;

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
        assertEquals(18, subjectRepository.countByUserId(savedA.getId()));
        for (String courseName : new String[] {
                "Đại số tuyến tính",
                "Toán rời rạc",
                "Cấu trúc dữ liệu và giải thuật",
                "Lập trình hướng đối tượng",
                "Hệ điều hành",
                "Kiến trúc máy tính",
                "Công nghệ phần mềm",
                "Phân tích thiết kế hệ thống"
        }) {
            var course = subjectRepository.findByUserIdAndName(savedA.getId(), courseName).orElseThrow();
            assertTrue(questionRepository.countByUserIdAndSubjectIdAndStatus(
                    savedA.getId(), course.getId(), Question.Status.ACTIVE) >= 40, courseName);
        }
        var algorithmsSubject = subjectRepository.findByUserIdAndName(
                savedA.getId(), "Cấu trúc dữ liệu và giải thuật").orElseThrow();
        var mathSubject = subjectRepository.findByUserIdAndName(savedA.getId(), "THPT - Toán").orElseThrow();
        var mathChapters = chapterRepository.findBySubjectIdOrderByOrderIndexAscIdAsc(mathSubject.getId());
        assertEquals(9, mathChapters.size());
        assertEquals(2, lessonRepository.countByChapterId(mathChapters.get(0).getId()));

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
        MvcResult examResult = mockMvc.perform(post("/api/v1/exams")
                        .header("Authorization", "Bearer " + accessA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateExamRequest(
                                algorithmsSubject.getId(), null, "PTIT - 40 câu", 40, null, 60))))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode examJson = objectMapper.readTree(
                examResult.getResponse().getContentAsString(StandardCharsets.UTF_8));
        assertEquals(40, examJson.path("data").path("totalQuestions").asInt());
        JsonNode examQuestions = examJson.path("data").path("questions");
        assertEquals(40, examQuestions.size());
        assertEquals(4, examQuestions.get(0).path("options").size());

        mockMvc.perform(get("/api/v1/lessons")
                        .param("chapterId", mathChapters.get(0).getId().toString())
                        .header("Authorization", "Bearer " + accessA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].name").isNotEmpty())
                .andExpect(jsonPath("$.data[0].learningObjective").isNotEmpty());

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
        mockMvc.perform(get("/api/v1/lessons")
                        .param("chapterId", mathChapters.get(0).getId().toString())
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
