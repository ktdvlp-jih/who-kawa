package com.whokawa.ai.client;

import com.whokawa.ai.dto.AiHealth;
import com.whokawa.ai.dto.FortuneRequest;
import com.whokawa.ai.dto.FortuneResponse;
import com.whokawa.ai.dto.PersonalityMatchRequest;
import com.whokawa.ai.dto.PersonalityMatchResponse;
import com.whokawa.ai.dto.PhotoAnalyzeRequest;
import com.whokawa.ai.dto.PhotoAnalyzeResponse;
import com.whokawa.ai.dto.ReportGenerateRequest;
import com.whokawa.ai.dto.ReportGenerateResponse;
import com.whokawa.common.exception.BusinessException;
import com.whokawa.common.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Slf4j
@Component
public class AiServiceClient {

    private final RestClient aiRestClient;

    public AiServiceClient(RestClient aiRestClient) {
        this.aiRestClient = aiRestClient;
    }

    public PhotoAnalyzeResponse analyzePhoto(PhotoAnalyzeRequest request) {
        return post("/internal/v1/photo/analyze", request, PhotoAnalyzeResponse.class, "사진 분석");
    }

    public PersonalityMatchResponse matchPersonality(PersonalityMatchRequest request) {
        return post("/internal/v1/personality/match", request, PersonalityMatchResponse.class, "성격 매칭");
    }

    public ReportGenerateResponse generateReport(ReportGenerateRequest request) {
        return post("/internal/v1/report/generate", request, ReportGenerateResponse.class, "리포트 생성");
    }

    public FortuneResponse generateFortune(FortuneRequest request) {
        return post("/internal/v1/fortune", request, FortuneResponse.class, "운세 생성");
    }

    public boolean isHealthy() {
        try {
            AiHealth health = health();
            return health != null && "ok".equalsIgnoreCase(health.status());
        } catch (RestClientException ex) {
            log.warn("AI health check failed: {}", ex.getMessage());
            return false;
        }
    }

    public AiHealth health() {
        try {
            return aiRestClient.get()
                    .uri("/health")
                    .retrieve()
                    .body(AiHealth.class);
        } catch (RestClientException ex) {
            log.warn("AI health fetch failed: {}", ex.getMessage());
            return null;
        }
    }

    private <T> T post(String uri, Object body, Class<T> type, String label) {
        try {
            T response = aiRestClient.post()
                    .uri(uri)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(type);
            if (response == null) {
                throw new BusinessException(ErrorCode.AI_SERVICE_ERROR, label + " 응답이 비어 있습니다.");
            }
            return response;
        } catch (RestClientException ex) {
            log.error("AI {} failed: {}", label, ex.getMessage());
            throw new BusinessException(ErrorCode.AI_SERVICE_ERROR, "AI 서비스 호출에 실패했습니다.");
        }
    }
}
