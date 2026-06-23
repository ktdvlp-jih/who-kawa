package com.whokawa.ai.dto;

import java.util.Map;

public record FortuneRequest(String primaryCharacter, Map<String, Integer> happiness) {
}
