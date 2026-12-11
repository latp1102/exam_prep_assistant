package com.examprep;

import com.examprep.dto.request.*;
import com.examprep.integration.ai.AiProviderCallException;
import com.examprep.integration.ai.AiRawResponse;
import com.examprep.integration.ai.GeminiAiClient;
import com.examprep.repository.AICallLogRepository;
import com.examprep.repository.QuestionRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MaterialAndAiIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private QuestionRepository questionRepository;
    @Autowired private AICallLogRepository aiCallLogRepository;

    @MockBean
    private GeminiAiClient geminiAiClient;

    @Test
    void uploadPdf_aiPreviewWithoutPersist_approveTransactional_andTimeoutHandling() throws Exception {
        when(geminiAiClient.getProviderName()).thenReturn("gemini");

        // Register & login
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new RegisterRequest("aitest@test.com", "AI Tester", "Pass1234", "Pass1234"))))
                .andExpect(status().isCreated());

        MvcResult loginRes = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("aitest@test.com", "Pass1234"))))
                .andExpect(status().isOk())
                .andReturn();
        String token = objectMapper.readTree(loginRes.getResponse().getContentAsString(StandardCharsets.UTF_8))
                .path("data").path("accessToken").asText();

        // Create Subject
        MvcResult subRes = mockMvc.perform(post("/api/v1/subjects")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SubjectRequest("Mạng máy tính", "TCP/IP"))))
                .andExpect(status().isCreated())
                .andReturn();
        long subjectId = objectMapper.readTree(subRes.getResponse().getContentAsString(StandardCharsets.UTF_8))
                .path("data").path("id").asLong();

        // Invalid file disguised as .pdf -> 415
        MockMultipartFile fakePdf = new MockMultipartFile(
                "file", "malware.pdf", "application/pdf",
                "MZ_NOT_A_REAL_PDF".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/api/v1/materials/upload")
                        .file(fakePdf)
                        .param("subjectId", String.valueOf(subjectId))
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnsupportedMediaType());

        // Valid PDF created in memory via PDFBox
        byte[] pdfBytes = createSamplePdfBytes("TCP uses a three-way handshake (SYN, SYN-ACK, ACK) to establish reliable connections.");
        MockMultipartFile realPdf = new MockMultipartFile(
                "file", "tcp_lecture.pdf", "application/pdf", pdfBytes);

        MvcResult uploadRes = mockMvc.perform(multipart("/api/v1/materials/upload")
                        .file(realPdf)
                        .param("subjectId", String.valueOf(subjectId))
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated())
                .andReturn();
        long materialId = objectMapper.readTree(uploadRes.getResponse().getContentAsString(StandardCharsets.UTF_8))
                .path("data").path("id").asLong();

        // Wait for async extraction to finish (max 5s)
        String status = "PROCESSING";
        for (int i = 0; i < 25; i++) {
            MvcResult detailRes = mockMvc.perform(get("/api/v1/materials/" + materialId)
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andReturn();
            status = objectMapper.readTree(detailRes.getResponse().getContentAsString(StandardCharsets.UTF_8))
                    .path("data").path("status").asText();
            if ("READY".equals(status)) break;
            Thread.sleep(150);
        }
        assertEquals("READY", status);

        long countBeforePreview = questionRepository.count();

        // Mock AI response
        String aiJson = """
                {
                  "questions": [
                    {
                      "content": "Giao thức TCP sử dụng cơ chế bắt tay mấy bước để thiết lập kết nối?",
                      "options": [
                        {"content": "2 bước", "isCorrect": false},
                        {"content": "3 bước (SYN, SYN-ACK, ACK)", "isCorrect": true},
                        {"content": "4 bước", "isCorrect": false},
                        {"content": "Không cần bắt tay", "isCorrect": false}
                      ],
                      "difficulty": "EASY",
                      "explanation": "TCP dùng three-way handshake."
                    }
                  ]
                }
                """;
        when(geminiAiClient.call(anyString(), anyString()))
                .thenReturn(new AiRawResponse(aiJson, 120, 90, "gemini-3.8-flash"));

        // Generate preview -> MUST NOT write to DB
        MvcResult previewRes = mockMvc.perform(post("/api/v1/ai/questions/generate")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AiGenerateQuestionsRequest(subjectId, materialId, null, 1, "EASY"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalPresented").value(1))
                .andReturn();
        assertEquals(countBeforePreview, questionRepository.count());

        // Approve invalid batch (1 valid + 1 with 2 correct options) -> 400 + full rollback
        AiApproveQuestionsRequest badBatch = new AiApproveQuestionsRequest(
                subjectId, materialId, null,
                List.of(
                        new AiApproveQuestionsRequest.ApprovedQuestionItem(
                                "Câu hợp lệ 12345?", "Giải thích", com.examprep.entity.Question.Difficulty.EASY,
                                List.of(
                                        new QuestionRequest.QuestionOptionRequest("A", true),
                                        new QuestionRequest.QuestionOptionRequest("B", false)
                                )
                        ),
                        new AiApproveQuestionsRequest.ApprovedQuestionItem(
                                "Câu lỗi 2 đáp án?", "Giải thích", com.examprep.entity.Question.Difficulty.EASY,
                                List.of(
                                        new QuestionRequest.QuestionOptionRequest("A", true),
                                        new QuestionRequest.QuestionOptionRequest("B", true)
                                )
                        )
                )
        );
        mockMvc.perform(post("/api/v1/ai/questions/approve")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(badBatch)))
                .andExpect(status().isBadRequest());
        assertEquals(countBeforePreview, questionRepository.count());

        // Approve valid batch -> saved with source=AI
        JsonNode previewNode = objectMapper.readTree(previewRes.getResponse().getContentAsString(StandardCharsets.UTF_8))
                .path("data").path("preview").get(0);
        AiApproveQuestionsRequest goodBatch = new AiApproveQuestionsRequest(
                subjectId, materialId, null,
                List.of(new AiApproveQuestionsRequest.ApprovedQuestionItem(
                        previewNode.path("content").asText(),
                        previewNode.path("explanation").asText(),
                        com.examprep.entity.Question.Difficulty.EASY,
                        List.of(
                                new QuestionRequest.QuestionOptionRequest("2 bước", false),
                                new QuestionRequest.QuestionOptionRequest("3 bước (SYN, SYN-ACK, ACK)", true),
                                new QuestionRequest.QuestionOptionRequest("4 bước", false),
                                new QuestionRequest.QuestionOptionRequest("Không cần bắt tay", false)
                        )
                ))
        );
        mockMvc.perform(post("/api/v1/ai/questions/approve")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(goodBatch)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.savedCount").value(1));
        assertEquals(countBeforePreview + 1, questionRepository.count());

        // AI Timeout -> 503 + logged
        long logsBefore = aiCallLogRepository.count();
        when(geminiAiClient.call(anyString(), anyString()))
                .thenThrow(new AiProviderCallException("Timeout", 504, true, false, null));

        mockMvc.perform(post("/api/v1/ai/questions/generate")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AiGenerateQuestionsRequest(subjectId, materialId, null, 1, "EASY"))))
                .andExpect(status().isServiceUnavailable());
        assertEquals(logsBefore + 1, aiCallLogRepository.count());
    }

    private byte[] createSamplePdfBytes(String text) throws Exception {
        try (PDDocument doc = new PDDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            doc.addPage(page);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA, 12);
                cs.newLineAtOffset(50, 700);
                cs.showText(text);
                cs.endText();
            }
            doc.save(out);
            return out.toByteArray();
        }
    }
}
