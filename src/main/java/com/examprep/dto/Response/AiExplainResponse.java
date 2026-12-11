package com.examprep.dto.response;

import java.util.List;

public record AiExplainResponse(
        String correctExplanation,
        List<WrongOptionExplanation> wrongExplanations,
        List<String> keyPoints,
        boolean grounded,
        String disclaimer
) {
    public record WrongOptionExplanation(
            String option,
            String reason
    ) {}
}
