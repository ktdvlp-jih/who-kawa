package com.whokawa.quiz.repository;

import com.whokawa.quiz.entity.QuizQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizQuestionRepository extends JpaRepository<QuizQuestion, Long> {

    List<QuizQuestion> findByActiveYnOrderBySortOrderAsc(String activeYn);

    long count();
}
