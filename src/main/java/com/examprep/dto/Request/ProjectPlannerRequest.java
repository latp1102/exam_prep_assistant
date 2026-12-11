package com.examprep.dto.request;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotNull;

public record ProjectPlannerRequest(
        @NotNull(message = "Dữ liệu workspace không được để trống")
        JsonNode workspace
) {}
