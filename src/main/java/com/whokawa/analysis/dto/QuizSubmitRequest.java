package com.whokawa.analysis.dto;

import java.util.List;

public record QuizSubmitRequest(List<QuizAnswerItem> answers) {
}
