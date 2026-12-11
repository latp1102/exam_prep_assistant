package com.examprep;

import com.examprep.dto.request.*;
import com.examprep.entity.Question;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ExamAndAnalyticsIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void examCreation_hiddenAnswers_idempotentSubmit_postSubmitLock_andDashboard() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new RegisterRequest("exam@test.com", "Exam User", "Pass1234", "Pass1234"))))
                .andExpect(status().isCreated());

        MvcResult loginRes = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("exam@test.com", "Pass1234"))))
                .andExpect(status().isOk())
                .andReturn();
        String token = objectMapper.readTree(loginRes.getResponse().getContentAsString(StandardCharsets.UTF_8))
                .path("data").path("accessToken").asText();

        // Subject & Chapter
        MvcResult subRes = mockMvc.perform(post("/api/v1/subjects")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SubjectRequest("Giải tích 1", "Toán cao cấp"))))
                .andExpect(status().isCreated())
                .andReturn();
        long subjectId = objectMapper.readTree(subRes.getResponse().getContentAsString(StandardCharsets.UTF_8))
                .path("data").path("id").asLong();

        MvcResult chRes = mockMvc.perform(post("/api/v1/chapters")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ChapterRequest(subjectId, "Chương 1: Giới hạn", "Lim", 1))))
                .andExpect(status().isCreated())
                .andReturn();
        long chapterId = objectMapper.readTree(chRes.getResponse().getContentAsString(StandardCharsets.UTF_8))
                .path("data").path("id").asLong();

        // Invalid question (0 correct) -> 400
        mockMvc.perform(post("/api/v1/questions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new QuestionRequest(
                                subjectId, chapterId, null, "Câu sai?", null, Question.Difficulty.EASY,
                                List.of(
                                        new QuestionRequest.QuestionOptionRequest("A", false),
                                        new QuestionRequest.QuestionOptionRequest("B", false)
                                )))))
                .andExpect(status().isBadRequest());

        // Create 2 valid questions (option 1 is correct)
        for (int i = 1; i <= 2; i++) {
            mockMvc.perform(post("/api/v1/questions")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(new QuestionRequest(
                                    subjectId, chapterId, null, "Đạo hàm câu " + i + "?", "Giải thích " + i,
                                    Question.Difficulty.EASY,
                                    List.of(
                                            new QuestionRequest.QuestionOptionRequest("Đáp án đúng", true),
                                            new QuestionRequest.QuestionOptionRequest("Đáp án sai", false)
                                    )))))
                    .andExpect(status().isCreated());
        }

        // Request 5 questions when only 2 exist -> 422
        mockMvc.perform(post("/api/v1/exams")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateExamRequest(subjectId, chapterId, "Đề thiếu câu", 5, Question.Difficulty.EASY, 15))))
                .andExpect(status().isUnprocessableEntity());

        // Create exam with 2 questions
        MvcResult examRes = mockMvc.perform(post("/api/v1/exams")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateExamRequest(subjectId, chapterId, "Đề kiểm tra 1", 2, Question.Difficulty.EASY, 15))))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode examData = objectMapper.readTree(examRes.getResponse().getContentAsString(StandardCharsets.UTF_8)).path("data");
        long examId = examData.path("examId").asLong();

        // Verify isCorrect is hidden while IN_PROGRESS
        JsonNode q1 = examData.path("questions").get(0);
        JsonNode q2 = examData.path("questions").get(1);
        assertTrue(q1.path("options").get(0).path("isCorrect").isNull());

        // Answer q1 correctly ("Đáp án đúng"), q2 wrongly ("Đáp án sai")
        long q1Id = q1.path("questionId").asLong();
        long q1CorrectOptId = findOptionIdByText(q1.path("options"), "Đáp án đúng");
        long q2Id = q2.path("questionId").asLong();
        long q2WrongOptId = findOptionIdByText(q2.path("options"), "Đáp án sai");

        mockMvc.perform(put("/api/v1/exams/" + examId + "/answers")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SaveExamAnswerRequest(q1Id, q1CorrectOptId, true))))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/v1/exams/" + examId + "/answers")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SaveExamAnswerRequest(q2Id, q2WrongOptId, false))))
                .andExpect(status().isOk());

        // Submit exam -> 1/2 correct = 5.00 score
        MvcResult submit1 = mockMvc.perform(post("/api/v1/exams/" + examId + "/submit")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("SUBMITTED"))
                .andExpect(jsonPath("$.data.correctCount").value(1))
                .andExpect(jsonPath("$.data.wrongCount").value(1))
                .andExpect(jsonPath("$.data.score").value(5.0))
                .andReturn();

        // Submit again (idempotent) -> same score, 1 result
        mockMvc.perform(post("/api/v1/exams/" + examId + "/submit")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.score").value(5.0));

        // Attempt to change answer after submit -> 409
        mockMvc.perform(put("/api/v1/exams/" + examId + "/answers")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SaveExamAnswerRequest(q2Id, q1CorrectOptId, false))))
                .andExpect(status().isConflict());

        // Soft-delete q1 -> exam history still intact
        mockMvc.perform(delete("/api/v1/questions/" + q1Id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/exams/" + examId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.questions.length()").value(2));

        // Dashboard analytics reflects 1 completed exam, avgScore = 5.0, weak topic chapter 1 (50%)
        mockMvc.perform(get("/api/v1/analytics/dashboard")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.completedExams").value(1))
                .andExpect(jsonPath("$.data.averageScore").value(5.0))
                .andExpect(jsonPath("$.data.weakTopics[0].chapterId").value(chapterId));
    }

    private long findOptionIdByText(JsonNode options, String text) {
        for (JsonNode opt : options) {
            if (text.equals(opt.path("content").asText())) {
                return opt.path("id").asLong();
            }
        }
        throw new IllegalStateException("Option not found: " + text);
    }
}
