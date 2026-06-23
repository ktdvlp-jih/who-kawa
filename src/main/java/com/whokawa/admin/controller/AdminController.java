package com.whokawa.admin.controller;

import com.whokawa.admin.dto.AdminResetPasswordRequest;
import com.whokawa.admin.dto.AdminUserDetail;
import com.whokawa.admin.dto.AdminUserPatchRequest;
import com.whokawa.admin.dto.AdminUserSummary;
import com.whokawa.admin.service.AdminSystemService;
import com.whokawa.admin.service.AdminUserService;
import com.whokawa.analysis.dto.AdminSessionSummary;
import com.whokawa.analysis.service.AnalysisService;
import com.whokawa.common.response.ApiResponse;
import com.whokawa.common.response.PageResponse;
import com.whokawa.quiz.dto.QuizQuestionDto;
import com.whokawa.quiz.service.QuizService;
import com.whokawa.user.entity.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final AdminUserService adminUserService;
    private final AdminSystemService adminSystemService;
    private final AnalysisService analysisService;
    private final QuizService quizService;

    @GetMapping("/users")
    public ApiResponse<PageResponse<AdminUserSummary>> users(
            @RequestParam(required = false) String loginId,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) UserRole role,
            @RequestParam(required = false) String useYn,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(adminUserService.list(loginId, userName, role, useYn, page, size));
    }

    @GetMapping("/users/{userId}")
    public ApiResponse<AdminUserDetail> user(@PathVariable Long userId) {
        return ApiResponse.ok(adminUserService.get(userId));
    }

    @PatchMapping("/users/{userId}")
    public ApiResponse<AdminUserDetail> patchUser(@PathVariable Long userId,
                                                  @RequestBody AdminUserPatchRequest request) {
        return ApiResponse.ok(adminUserService.patch(userId, request));
    }

    @PostMapping("/users/{userId}/reset-password")
    public ApiResponse<Void> resetPassword(@PathVariable Long userId,
                                           @RequestBody AdminResetPasswordRequest request) {
        adminUserService.resetPassword(userId, request);
        return ApiResponse.ok(null);
    }

    @GetMapping("/analysis-sessions")
    public ApiResponse<PageResponse<AdminSessionSummary>> analysisSessions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(analysisService.listSessions(page, size));
    }

    @GetMapping("/quiz/questions")
    public ApiResponse<List<QuizQuestionDto>> quizQuestions() {
        return ApiResponse.ok(quizService.listActiveQuestions());
    }

    @GetMapping("/system/health")
    public ApiResponse<Map<String, Object>> systemHealth() {
        return ApiResponse.ok(adminSystemService.health());
    }

    @GetMapping("/system/stats")
    public ApiResponse<Map<String, Object>> systemStats() {
        return ApiResponse.ok(adminSystemService.stats());
    }

    @GetMapping("/system/config-summary")
    public ApiResponse<Map<String, Object>> configSummary() {
        return ApiResponse.ok(adminSystemService.configSummary());
    }
}
