package com.whokawa.ai.dto;

import java.util.Map;

public record PersonalityMatchRequest(
        PhotoAnalyzeResponse photoMetrics,
        Map<String, Integer> quizScores
) {
}
