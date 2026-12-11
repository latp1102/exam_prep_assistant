package com.examprep.dto.response;

import com.fasterxml.jackson.databind.JsonNode;

import java.time.LocalDateTime;

public record ProjectPlannerResponse(JsonNode workspace, LocalDateTime updatedAt) {}
