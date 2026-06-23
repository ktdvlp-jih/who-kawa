package com.whokawa.quiz.controller;

import com.whokawa.common.response.ApiResponse;
import com.whokawa.quiz.dto.QuizQuestionDto;
import com.whokawa.quiz.service.QuizService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/quiz")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;

    @GetMapping("/questions")
    public ApiResponse<List<QuizQuestionDto>> questions() {
        return ApiResponse.ok(quizService.listActiveQuestions());
    }
}
