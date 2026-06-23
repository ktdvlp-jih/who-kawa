package com.whokawa.admin.service;

import com.whokawa.ai.client.AiServiceClient;
import com.whokawa.analysis.repository.AnalysisSessionRepository;
import com.whokawa.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminSystemService {

    private final DataSource dataSource;
    private final AiServiceClient aiServiceClient;
    private final UserRepository userRepository;
    private final AnalysisSessionRepository analysisSessionRepository;

    @Value("${who-kawa.cors.origins:}")
    private String corsOrigins;

    public Map<String, Object> health() {
        Map<String, Object> ai = new HashMap<>();
        ai.put("status", aiServiceClient.isHealthy() ? "UP" : "DOWN");
        try {
            var aiHealth = aiServiceClient.health();
            ai.put("model", aiHealth != null ? aiHealth.model() : "unknown");
        } catch (Exception e) {
            ai.put("model", "unknown");
        }
        return Map.of(
                "spring", "UP",
                "database", databaseUp() ? "UP" : "DOWN",
                "aiService", ai,
                "checkedAt", java.time.LocalDateTime.now().toString()
        );
    }

    public Map<String, Object> stats() {
        return Map.of(
                "userCount", userRepository.count(),
                "activeUserCount", userRepository.countByUseYn("Y"),
                "analysisSessionCount", analysisSessionRepository.count(),
                "analyzedSessionCount", analysisSessionRepository.findAll().stream()
                        .filter(s -> s.getStatus() != null && s.getStatus().name().equals("ANALYZED"))
                        .count()
        );
    }

    public Map<String, Object> configSummary() {
        return Map.of(
                "corsOrigins", corsOrigins,
                "aiHealthy", aiServiceClient.isHealthy()
        );
    }

    private boolean databaseUp() {
        try (Connection conn = dataSource.getConnection()) {
            return conn.isValid(2);
        } catch (Exception e) {
            return false;
        }
    }
}
