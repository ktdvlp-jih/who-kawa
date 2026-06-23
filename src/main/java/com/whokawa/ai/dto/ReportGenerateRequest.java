package com.whokawa.ai.dto;

import java.util.Map;

public record ReportGenerateRequest(
        String primaryCharacter,
        Map<String, Integer> similarities,
        PhotoAnalyzeResponse photoMetrics,
        Map<String, Integer> quizScores
) {
}
