package com.whokawa.analysis.dto;

import com.whokawa.analysis.AnalysisStatus;

public record AdminSessionSummary(
        Long id,
        AnalysisStatus status,
        String primaryCharacter,
        Long userId,
        String createdAt
) {
}
