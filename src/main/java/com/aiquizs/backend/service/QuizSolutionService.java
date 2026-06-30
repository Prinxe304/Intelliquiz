// /Users/macbook/IdeaProjects/AIQuizs/src/main/java/com/aiquizs/backend/service/QuizSolutionService.java
package com.aiquizs.backend.service;

import com.aiquizs.backend.dto.SolutionResponse;
import com.aiquizs.backend.entity.Question;
import com.aiquizs.backend.entity.QuizSession;
import com.aiquizs.backend.entity.UserAnswer;
import com.aiquizs.backend.entity.Users;
import com.aiquizs.backend.repo.QuestionRepo;
import com.aiquizs.backend.repo.QuizSessionRepo;
import com.aiquizs.backend.repo.UserAnswerRepo;
import com.aiquizs.backend.repo.UsersRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collector;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuizSolutionService {

    private final QuizSessionRepo quizSessionRepo;
    private final QuestionRepo questionRepo;
    private final UserAnswerRepo userAnswerRepo;


    public SolutionResponse getSolutions(Long quizSessionId, Long userId) {
        QuizSession session = quizSessionRepo.findById(quizSessionId)
                .orElseThrow(() -> new RuntimeException("Quiz Session Not Found"));

        if (!session.getUsers().getId().equals(userId)) {
            throw new RuntimeException("Not allowed");
        }

        if (!session.isSubmitted()) {
            throw new RuntimeException("Submit quiz first");
        }

        List<Question> questions = questionRepo.findByQuizSessionId(quizSessionId);

        List<UserAnswer> userAnswers = userAnswerRepo.findByQuizSessionId(quizSessionId);
        Map<Long , UserAnswer> userAnswerMap = userAnswers.stream().collect(
                Collectors.toMap(a -> a.getQuestion().getId(), a -> a)
        );

        return SolutionResponse.builder()
                .quizSessionId(session.getId())
                .score(session.getScore())
                .totalQuestions(session.getQuestionCount())
                .questions(
                        questions.stream().map(q -> {
                            UserAnswer ua = userAnswerMap.get(q.getId());

                            return SolutionResponse.QuestionSolutionDto.builder()
                                    .id(q.getId())
                                    .topic(q.getTopic())
                                    .questionText(q.getQuestionText())
                                    .options(
                                            q.getOptions().stream().map(o ->
                                                    SolutionResponse.OptionDto.builder()
                                                            .idx(o.getIdx())
                                                            .text(o.getText())
                                                            .build()
                                            ).toList()
                                    )
                                    .correctIndex(q.getCorrectIndex())
                                    .explanation(q.getExplanation())
                                    .selectedIndex(ua == null ? null : ua.getSelectedIndex())
                                    .correct(ua != null && ua.isCorrect())
                                    .build();
                        }).toList()
                )
                .build();
    }
}
