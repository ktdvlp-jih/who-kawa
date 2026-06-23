package com.whokawa.ai.dto;

public record PhotoAnalyzeResponse(
        int cuteness,
        int friendliness,
        int adventure,
        int madness,
        int appetite,
        int stressResistance,
        String source
) {
}
