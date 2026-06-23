package com.whokawa.quiz.seed;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.whokawa.quiz.entity.QuizOption;
import com.whokawa.quiz.entity.QuizQuestion;
import com.whokawa.quiz.repository.QuizQuestionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class QuizSeedRunner implements ApplicationRunner {

    private final QuizQuestionRepository quizQuestionRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (quizQuestionRepository.count() > 0) {
            return;
        }
        log.info("Seeding default Chiikawa personality quiz questions");
        int order = 1;
        for (SeedQuestion seed : defaultQuestions()) {
            QuizQuestion question = new QuizQuestion();
            question.setText(seed.text());
            question.setSortOrder(order++);
            int optionOrder = 1;
            for (SeedOption option : seed.options()) {
                QuizOption quizOption = new QuizOption();
                quizOption.setQuestion(question);
                quizOption.setText(option.text());
                quizOption.setSortOrder(optionOrder++);
                quizOption.setScoreWeightsJson(toJson(option.weights()));
                question.getOptions().add(quizOption);
            }
            quizQuestionRepository.save(question);
        }
    }

    private String toJson(Map<String, Integer> weights) {
        try {
            return objectMapper.writeValueAsString(weights);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }

    private record SeedQuestion(String text, List<SeedOption> options) {
    }

    private record SeedOption(String text, Map<String, Integer> weights) {
    }

    private List<SeedQuestion> defaultQuestions() {
        return List.of(
                q("어려운 일이 생기면?", List.of(
                        o("침착하게 해결한다.", w(3, 1, 0, 2, 1)),
                        o("친구에게 도움을 요청한다.", w(2, 2, 1, 3, 0)),
                        o("일단 운다.", w(0, 4, 1, 0, 1)),
                        o("도망간다.", w(1, 1, 4, 0, 0))
                )),
                q("맛있는 음식을 발견하면?", List.of(
                        o("친구와 나눈다.", w(3, 2, 0, 1, 1)),
                        o("혼자 먹는다.", w(1, 0, 2, 4, 2)),
                        o("사진을 찍는다.", w(2, 1, 3, 1, 0)),
                        o("남의 것도 탐난다.", w(0, 1, 4, 0, 1))
                )),
                q("주말에 가장 하고 싶은 일은?", List.of(
                        o("집에서 푹 쉰다.", w(1, 2, 0, 4, 2)),
                        o("새로운 모험을 떠난다.", w(4, 0, 3, 0, 0)),
                        o("친구들과 놀러 간다.", w(2, 2, 2, 1, 0)),
                        o("계획 없이 즉흥적으로 움직인다.", w(1, 0, 4, 1, 0))
                )),
                q("스트레스를 받으면?", List.of(
                        o("맛있는 걸 먹는다.", w(1, 2, 1, 4, 1)),
                        o("운동으로 푼다.", w(3, 1, 2, 0, 0)),
                        o("혼자 조용히 있는다.", w(0, 3, 1, 2, 3)),
                        o("갑자기 이상한 행동을 한다.", w(0, 0, 4, 0, 1))
                )),
                q("친구가 싸움을 하면?", List.of(
                        o("중재한다.", w(2, 3, 0, 3, 1)),
                        o("몰래 도망간다.", w(1, 2, 2, 1, 0)),
                        o("더 큰 사건을 만든다.", w(0, 0, 4, 0, 0)),
                        o("그냥 지켜본다.", w(1, 1, 1, 2, 4))
                )),
                q("선물을 받으면?", List.of(
                        o("기쁨을 숨기지 못한다.", w(4, 1, 2, 1, 0)),
                        o("의심부터 한다.", w(0, 3, 1, 1, 2)),
                        o("바로 개봉한다.", w(2, 0, 4, 0, 0)),
                        o("나중에 천천히 연다.", w(1, 2, 0, 3, 3))
                )),
                q("새로운 사람을 만나면?", List.of(
                        o("먼저 다가간다.", w(3, 1, 3, 1, 0)),
                        o("상대가 다가오길 기다린다.", w(1, 2, 0, 3, 2)),
                        o("긴장해서 말을 못 한다.", w(0, 4, 1, 1, 1)),
                        o("이상한 농담을 던진다.", w(1, 0, 4, 0, 0))
                )),
                q("위험한 상황에서 당신은?", List.of(
                        o("용감하게 맞선다.", w(4, 0, 2, 0, 0)),
                        o("눈물을 흘리며 버틴다.", w(0, 4, 0, 1, 0)),
                        o("예상 밖의 방법을 쓴다.", w(1, 0, 4, 0, 1)),
                        o("조용히 숨는다.", w(1, 1, 0, 2, 4))
                )),
                q("돈이 생기면?", List.of(
                        o("저축한다.", w(2, 3, 0, 2, 2)),
                        o("맛있는 걸 산다.", w(1, 1, 2, 4, 1)),
                        o("친구에게 쏜다.", w(3, 2, 2, 1, 0)),
                        o("충동구매한다.", w(0, 0, 4, 1, 0))
                )),
                q("아침에 일어나면?", List.of(
                        o("바로 출발한다.", w(3, 0, 3, 0, 0)),
                        o("5분만 더 잔다.", w(1, 3, 1, 3, 1)),
                        o("오늘 뭐 먹지 고민한다.", w(1, 1, 1, 4, 2)),
                        o("세상이 나를 시험하는 것 같다.", w(0, 4, 2, 0, 0))
                )),
                q("실수를 하면?", List.of(
                        o("빠르게 수습한다.", w(3, 1, 1, 1, 1)),
                        o("자책하며 우울해진다.", w(0, 4, 0, 1, 1)),
                        o("웃으며 넘긴다.", w(2, 0, 3, 2, 0)),
                        o("아무도 모르게 숨긴다.", w(1, 2, 1, 1, 4))
                )),
                q("당신의 매력 포인트는?", List.of(
                        o("귀여움", w(4, 2, 1, 2, 1)),
                        o("끈기", w(1, 4, 0, 1, 1)),
                        o("에너지", w(1, 0, 4, 0, 0)),
                        o("평온함", w(1, 1, 0, 4, 2))
                ))
        );
    }

    private static SeedQuestion q(String text, List<SeedOption> options) {
        return new SeedQuestion(text, options);
    }

    private static SeedOption o(String text, Map<String, Integer> weights) {
        return new SeedOption(text, weights);
    }

    private static Map<String, Integer> w(int chiikawa, int hachiware, int usagi, int momonga, int kurimanju) {
        return Map.of(
                "CHIIKAWA", chiikawa,
                "HACHIWARE", hachiware,
                "USAGI", usagi,
                "MOMONGA", momonga,
                "KURIMANJU", kurimanju
        );
    }
}
