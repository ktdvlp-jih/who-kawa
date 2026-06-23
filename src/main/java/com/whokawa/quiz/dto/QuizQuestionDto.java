package com.whokawa.quiz.dto;

import java.util.List;

public record QuizQuestionDto(Long id, String text, int sortOrder, List<QuizOptionDto> options) {
}
