package com.whokawa.ai.dto;

import java.util.Map;

public record PersonalityMatchResponse(
        String primaryCharacter,
        Map<String, Integer> similarities,
        Map<String, Integer> happiness,
        String source
) {
}
