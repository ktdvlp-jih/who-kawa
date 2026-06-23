package com.whokawa.analysis.dto;

import java.util.List;

public record AnalysisResultResponse(
        Long sessionId,
        String primaryCharacter,
        String primaryDisplayName,
        String emoji,
        List<CharacterScoreDto> similarities,
        List<HappinessScoreDto> happiness,
        String reportText,
        String fortuneText,
        PhotoMetricsDto photoMetrics
) {
}
