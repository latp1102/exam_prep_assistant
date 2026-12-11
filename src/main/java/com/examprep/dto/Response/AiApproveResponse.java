package com.examprep.dto.response;

import java.util.List;

public record AiApproveResponse(
        int savedCount,
        List<Long> questionIds
) {}
