package com.whokawa.analysis.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.whokawa.ai.client.AiServiceClient;
import com.whokawa.ai.dto.FortuneRequest;
import com.whokawa.ai.dto.FortuneResponse;
import com.whokawa.ai.dto.PersonalityMatchRequest;
import com.whokawa.ai.dto.PersonalityMatchResponse;
import com.whokawa.ai.dto.PhotoAnalyzeRequest;
import com.whokawa.ai.dto.PhotoAnalyzeResponse;
import com.whokawa.ai.dto.ReportGenerateRequest;
import com.whokawa.ai.dto.ReportGenerateResponse;
import com.whokawa.analysis.AnalysisStatus;
import com.whokawa.analysis.dto.AdminSessionSummary;
import com.whokawa.analysis.dto.AnalysisResultResponse;
import com.whokawa.analysis.dto.CharacterScoreDto;
import com.whokawa.analysis.dto.HappinessScoreDto;
import com.whokawa.analysis.dto.PhotoMetricsDto;
import com.whokawa.analysis.dto.QuizAnswerItem;
import com.whokawa.analysis.dto.QuizSubmitRequest;
import com.whokawa.analysis.dto.SessionResponse;
import com.whokawa.analysis.dto.ShareCardResponse;
import com.whokawa.analysis.entity.AnalysisSession;
import com.whokawa.analysis.repository.AnalysisSessionRepository;
import com.whokawa.auth.util.AuthUtil;
import com.whokawa.character.CharacterCatalog;
import com.whokawa.character.CharacterType;
import com.whokawa.common.exception.BusinessException;
import com.whokawa.common.exception.ErrorCode;
import com.whokawa.common.response.PageResponse;
import com.whokawa.quiz.entity.QuizOption;
import com.whokawa.quiz.service.QuizService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalysisService {

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final AnalysisSessionRepository sessionRepository;
    private final QuizService quizService;
    private final AiServiceClient aiServiceClient;
    private final ObjectMapper objectMapper;

    @Value("${who-kawa.storage.images-dir:storage/images}")
    private String imagesDir;

    @Transactional
    public SessionResponse createSession() {
        AnalysisSession session = new AnalysisSession();
        session.setStatus(AnalysisStatus.CREATED);
        try {
            if (AuthUtil.currentUserIdOptional().isPresent()) {
                session.setUserId(AuthUtil.currentUserIdOptional().get());
            }
        } catch (Exception ignored) {
            // anonymous flow
        }
        return new SessionResponse(sessionRepository.save(session).getId(), session.getStatus());
    }

    @Transactional
    public PhotoMetricsDto uploadPhoto(Long sessionId, MultipartFile file) throws IOException {
        AnalysisSession session = getSession(sessionId);
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "사진 파일이 필요합니다.");
        }

        Path dir = Paths.get(imagesDir);
        Files.createDirectories(dir);
        String filename = sessionId + "-" + UUID.randomUUID() + extensionOf(file.getOriginalFilename());
        Path saved = dir.resolve(filename);
        Files.write(saved, file.getBytes());
        session.setPhotoPath(saved.toString());

        String base64 = Base64.getEncoder().encodeToString(file.getBytes());
        String mime = file.getContentType() != null ? file.getContentType() : "image/jpeg";
        PhotoAnalyzeResponse ai = aiServiceClient.analyzePhoto(new PhotoAnalyzeRequest(base64, mime));
        PhotoMetricsDto metrics = toMetrics(ai);
        session.setPhotoMetricsJson(writeJson(metrics));
        session.setStatus(AnalysisStatus.PHOTO_UPLOADED);
        sessionRepository.save(session);
        return metrics;
    }

    @Transactional
    public void submitQuiz(Long sessionId, QuizSubmitRequest request) {
        AnalysisSession session = getSession(sessionId);
        if (request.answers() == null || request.answers().isEmpty()) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "답변이 필요합니다.");
        }
        session.setQuizAnswersJson(writeJson(request.answers()));
        session.setStatus(AnalysisStatus.QUIZ_COMPLETED);
        sessionRepository.save(session);
    }

    @Transactional
    public AnalysisResultResponse analyze(Long sessionId) {
        AnalysisSession session = getSession(sessionId);
        PhotoMetricsDto photoMetrics = readMetrics(session);
        Map<String, Integer> quizScores = computeQuizScores(session);
        PhotoAnalyzeResponse photoResponse = toPhotoResponse(photoMetrics);

        PersonalityMatchResponse match = aiServiceClient.matchPersonality(
                new PersonalityMatchRequest(photoResponse, quizScores));
        ReportGenerateResponse report = aiServiceClient.generateReport(
                new ReportGenerateRequest(match.primaryCharacter(), match.similarities(), photoResponse, quizScores));
        FortuneResponse fortune = aiServiceClient.generateFortune(
                new FortuneRequest(match.primaryCharacter(), match.happiness()));

        session.setCharacterScoresJson(writeJson(match.similarities()));
        session.setPrimaryCharacter(match.primaryCharacter());
        session.setHappinessScoresJson(writeJson(match.happiness()));
        session.setReportText(report.reportText());
        session.setFortuneText(fortune.fortuneText());
        session.setStatus(AnalysisStatus.ANALYZED);
        sessionRepository.save(session);

        return toResult(session, photoMetrics);
    }

    @Transactional(readOnly = true)
    public AnalysisResultResponse getResult(Long sessionId) {
        AnalysisSession session = getSession(sessionId);
        if (session.getStatus() != AnalysisStatus.ANALYZED) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "아직 분석이 완료되지 않았습니다.");
        }
        return toResult(session, readMetrics(session));
    }

    @Transactional(readOnly = true)
    public String getFortune(Long sessionId) {
        AnalysisSession session = getSession(sessionId);
        if (session.getFortuneText() == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "운세가 아직 생성되지 않았습니다.");
        }
        return session.getFortuneText();
    }

    @Transactional(readOnly = true)
    public ShareCardResponse getShareCard(Long sessionId) {
        AnalysisResultResponse result = getResult(sessionId);
        CharacterType type = CharacterType.valueOf(result.primaryCharacter());
        String tagline = CharacterCatalog.all().stream()
                .filter(c -> c.type() == type)
                .map(CharacterCatalog.CharacterProfile::tagline)
                .findFirst()
                .orElse("");
        String shareText = "나는 " + result.primaryDisplayName() + "형! 치이카와 인격 분석 연구소에서 확인해보세요.";
        return new ShareCardResponse(
                result.sessionId(),
                result.primaryCharacter(),
                result.primaryDisplayName(),
                result.emoji(),
                tagline,
                result.similarities(),
                shareText
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminSessionSummary> listSessions(int page, int size) {
        var result = sessionRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(page, size));
        List<AdminSessionSummary> content = result.getContent().stream()
                .map(s -> new AdminSessionSummary(
                        s.getId(),
                        s.getStatus(),
                        s.getPrimaryCharacter(),
                        s.getUserId(),
                        s.getCreatedAt() != null ? s.getCreatedAt().format(DT) : null
                ))
                .toList();
        return new PageResponse<>(content, page, size, result.getTotalElements(), result.getTotalPages());
    }

    private AnalysisResultResponse toResult(AnalysisSession session, PhotoMetricsDto photoMetrics) {
        Map<String, Integer> scores = readMap(session.getCharacterScoresJson());
        Map<String, Integer> happiness = readMap(session.getHappinessScoresJson());
        CharacterType primary = CharacterType.valueOf(session.getPrimaryCharacter());
        String emoji = CharacterCatalog.all().stream()
                .filter(c -> c.type() == primary)
                .map(CharacterCatalog.CharacterProfile::emoji)
                .findFirst()
                .orElse("✨");

        return new AnalysisResultResponse(
                session.getId(),
                primary.name(),
                primary.displayName(),
                emoji,
                toCharacterScores(scores),
                toHappinessScores(happiness),
                session.getReportText(),
                session.getFortuneText(),
                photoMetrics
        );
    }

    private List<CharacterScoreDto> toCharacterScores(Map<String, Integer> scores) {
        return scores.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .map(e -> {
                    CharacterType type = CharacterType.valueOf(e.getKey());
                    return new CharacterScoreDto(type.name(), type.displayName(), e.getValue());
                })
                .toList();
    }

    private List<HappinessScoreDto> toHappinessScores(Map<String, Integer> happiness) {
        Map<String, String> labels = Map.of(
                "happiness", "행복도",
                "sociability", "사회성",
                "cuteness", "귀여움",
                "survival", "생존력"
        );
        List<HappinessScoreDto> list = new ArrayList<>();
        for (Map.Entry<String, String> entry : labels.entrySet()) {
            list.add(new HappinessScoreDto(entry.getValue(), happiness.getOrDefault(entry.getKey(), 0)));
        }
        return list;
    }

    private Map<String, Integer> computeQuizScores(AnalysisSession session) {
        List<QuizAnswerItem> answers = readList(session.getQuizAnswersJson(), new TypeReference<>() {
        });
        Map<String, Integer> totals = new HashMap<>(CharacterCatalog.emptyScores());
        for (QuizAnswerItem answer : answers) {
            QuizOption option = quizService.getOption(answer.optionId());
            Map<String, Integer> weights = readMap(option.getScoreWeightsJson());
            weights.forEach((k, v) -> totals.merge(k, v, Integer::sum));
        }
        return totals;
    }

    private PhotoMetricsDto readMetrics(AnalysisSession session) {
        if (session.getPhotoMetricsJson() == null) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "사진 분석이 필요합니다.");
        }
        return readValue(session.getPhotoMetricsJson(), PhotoMetricsDto.class);
    }

    private PhotoAnalyzeResponse toPhotoResponse(PhotoMetricsDto metrics) {
        return new PhotoAnalyzeResponse(
                metrics.cuteness(),
                metrics.friendliness(),
                metrics.adventure(),
                metrics.madness(),
                metrics.appetite(),
                metrics.stressResistance(),
                "spring"
        );
    }

    private PhotoMetricsDto toMetrics(PhotoAnalyzeResponse ai) {
        return new PhotoMetricsDto(
                ai.cuteness(), ai.friendliness(), ai.adventure(),
                ai.madness(), ai.appetite(), ai.stressResistance()
        );
    }

    private AnalysisSession getSession(Long id) {
        return sessionRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "분석 세션을 찾을 수 없습니다."));
    }

    private String extensionOf(String name) {
        if (name == null || !name.contains(".")) {
            return ".jpg";
        }
        return name.substring(name.lastIndexOf('.'));
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private Map<String, Integer> readMap(String json) {
        if (json == null || json.isBlank()) {
            return new LinkedHashMap<>();
        }
        return readValue(json, new TypeReference<Map<String, Integer>>() {
        });
    }

    private <T> T readValue(String json, Class<T> type) {
        try {
            return objectMapper.readValue(json, type);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private <T> T readValue(String json, TypeReference<T> type) {
        try {
            return objectMapper.readValue(json, type);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private <T> List<T> readList(String json, TypeReference<List<T>> type) {
        try {
            return objectMapper.readValue(json, type);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
