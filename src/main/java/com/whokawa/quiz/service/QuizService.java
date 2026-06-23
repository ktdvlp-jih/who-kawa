package com.whokawa.quiz.service;

import com.whokawa.quiz.dto.QuizOptionDto;
import com.whokawa.quiz.dto.QuizQuestionDto;
import com.whokawa.quiz.entity.QuizOption;
import com.whokawa.quiz.entity.QuizQuestion;
import com.whokawa.quiz.repository.QuizQuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuizService {

    private final QuizQuestionRepository quizQuestionRepository;

    public List<QuizQuestionDto> listActiveQuestions() {
        return quizQuestionRepository.findByActiveYnOrderBySortOrderAsc("Y").stream()
                .map(this::toDto)
                .toList();
    }

    public QuizOption getOption(Long optionId) {
        return quizQuestionRepository.findAll().stream()
                .flatMap(q -> q.getOptions().stream())
                .filter(o -> o.getId().equals(optionId))
                .findFirst()
                .orElseThrow(() -> new com.whokawa.common.exception.BusinessException(
                        com.whokawa.common.exception.ErrorCode.NOT_FOUND, "선택지를 찾을 수 없습니다."));
    }

    private QuizQuestionDto toDto(QuizQuestion question) {
        List<QuizOptionDto> options = question.getOptions().stream()
                .map(o -> new QuizOptionDto(o.getId(), o.getText(), o.getSortOrder()))
                .toList();
        return new QuizQuestionDto(question.getId(), question.getText(), question.getSortOrder(), options);
    }
}
