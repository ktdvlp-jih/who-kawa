package com.whokawa.analysis.dto;

import java.util.List;

public record ShareCardResponse(
        Long sessionId,
        String primaryCharacter,
        String primaryDisplayName,
        String emoji,
        String tagline,
        List<CharacterScoreDto> similarities,
        String shareText
) {
}
