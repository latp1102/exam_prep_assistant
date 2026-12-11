package com.examprep;

import com.examprep.dto.request.LoginRequest;
import com.examprep.dto.request.RegisterRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProjectPlannerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void plannerWorkspace_isPrivateAndPersistsAllWorkbookSections() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new RegisterRequest("planner@test.com", "Planner User", "Pass1234", "Pass1234"))))
                .andExpect(status().isCreated());

        MvcResult login = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("planner@test.com", "Pass1234"))))
                .andExpect(status().isOk())
                .andReturn();
        String token = objectMapper.readTree(login.getResponse().getContentAsString(StandardCharsets.UTF_8))
                .path("data").path("accessToken").asText();

        mockMvc.perform(get("/api/v1/project-planner"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/project-planner")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.workspace").doesNotExist());

        Map<String, Object> project = Map.of("name", "Portfolio", "projectWeeks", "12");
        Map<String, Object> row = Map.of("id", "task-1", "code", "T01", "title", "Lên kế hoạch");
        Map<String, Object> workspace = Map.of(
                "project", project,
                "objectives", List.of(),
                "features", List.of(),
                "tasks", List.of(row),
                "weekPlans", List.of(),
                "risks", List.of(),
                "weeklyLogs", List.of(),
                "resources", List.of()
        );

        mockMvc.perform(put("/api/v1/project-planner")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("workspace", workspace))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.workspace.tasks[0].code").value("T01"));

        MvcResult loaded = mockMvc.perform(get("/api/v1/project-planner")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode persisted = objectMapper.readTree(loaded.getResponse().getContentAsString(StandardCharsets.UTF_8))
                .path("data").path("workspace");
        assertEquals("Portfolio", persisted.path("project").path("name").asText());
        assertEquals("T01", persisted.path("tasks").get(0).path("code").asText());

        MvcResult exported = mockMvc.perform(get("/api/v1/project-planner/export")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")))
                .andReturn();
        byte[] excelBytes = exported.getResponse().getContentAsByteArray();
        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(excelBytes))) {
            assertEquals("T01", workbook.getSheet("Task theo tuần").getRow(1).getCell(0).getStringCellValue());
            assertTrue(workbook.getSheet("Task theo tuần").getRow(1).getCell(9).getCellFormula().contains("TODAY()"));
            assertNotNull(workbook.getSheet("Dropdown options"));
        }

        MockMultipartFile excelFile = new MockMultipartFile(
                "file",
                "planner.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                excelBytes
        );
        mockMvc.perform(multipart("/api/v1/project-planner/import")
                        .file(excelFile)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.workspace.tasks[0].code").value("T01"));

        try (InputStream template = getClass().getClassLoader()
                .getResourceAsStream("templates/project-planner-template.xlsx")) {
            assertNotNull(template);
            MockMultipartFile populatedTemplate = new MockMultipartFile(
                    "file",
                    "Template_quan_ly_du_an_ca_nhan.xlsx",
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    template.readAllBytes()
            );
            mockMvc.perform(multipart("/api/v1/project-planner/import")
                            .file(populatedTemplate)
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.workspace.project.name").value("Website portfolio cá nhân (mẫu)"))
                    .andExpect(jsonPath("$.data.workspace.features[0].code").value("F01"));
        }

        Map<String, Object> invalidWorkspace = Map.of(
                "project", project,
                "objectives", List.of(),
                "features", List.of(),
                "tasks", "not-an-array",
                "weekPlans", List.of(),
                "risks", List.of(),
                "weeklyLogs", List.of(),
                "resources", List.of()
        );
        mockMvc.perform(put("/api/v1/project-planner")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("workspace", invalidWorkspace))))
                .andExpect(status().isBadRequest());
    }
}
