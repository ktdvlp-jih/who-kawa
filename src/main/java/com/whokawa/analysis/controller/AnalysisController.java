package com.whokawa.analysis.controller;

import com.whokawa.analysis.dto.AnalysisResultResponse;
import com.whokawa.analysis.dto.PhotoMetricsDto;
import com.whokawa.analysis.dto.QuizSubmitRequest;
import com.whokawa.analysis.dto.SessionResponse;
import com.whokawa.analysis.dto.ShareCardResponse;
import com.whokawa.analysis.service.AnalysisService;
import com.whokawa.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/analysis")
@RequiredArgsConstructor
public class AnalysisController {

    private final AnalysisService analysisService;

    @PostMapping("/sessions")
    public ApiResponse<SessionResponse> createSession() {
        return ApiResponse.ok(analysisService.createSession());
    }

    @PostMapping("/sessions/{id}/photo")
    public ApiResponse<PhotoMetricsDto> uploadPhoto(@PathVariable Long id,
                                                    @RequestPart("file") MultipartFile file) throws IOException {
        return ApiResponse.ok(analysisService.uploadPhoto(id, file));
    }

    @PostMapping("/sessions/{id}/quiz")
    public ApiResponse<Void> submitQuiz(@PathVariable Long id, @RequestBody QuizSubmitRequest request) {
        analysisService.submitQuiz(id, request);
        return ApiResponse.ok(null);
    }

    @PostMapping("/sessions/{id}/analyze")
    public ApiResponse<AnalysisResultResponse> analyze(@PathVariable Long id) {
        return ApiResponse.ok(analysisService.analyze(id));
    }

    @GetMapping("/sessions/{id}/result")
    public ApiResponse<AnalysisResultResponse> result(@PathVariable Long id) {
        return ApiResponse.ok(analysisService.getResult(id));
    }

    @GetMapping("/sessions/{id}/fortune")
    public ApiResponse<Map<String, String>> fortune(@PathVariable Long id) {
        return ApiResponse.ok(Map.of("fortune", analysisService.getFortune(id)));
    }

    @GetMapping("/sessions/{id}/share-card")
    public ApiResponse<ShareCardResponse> shareCard(@PathVariable Long id) {
        return ApiResponse.ok(analysisService.getShareCard(id));
    }
}
