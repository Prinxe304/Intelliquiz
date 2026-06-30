package com.aiquizs.backend.controller;

import com.aiquizs.backend.dto.*;
import com.aiquizs.backend.entity.Question;
import com.aiquizs.backend.entity.QuizSession;
import com.aiquizs.backend.entity.Users;
import com.aiquizs.backend.repo.UsersRepo;
import com.aiquizs.backend.service.QuizGenerateService;
import com.aiquizs.backend.service.QuizHistoryService;
import com.aiquizs.backend.service.QuizSolutionService;
import com.aiquizs.backend.service.QuizSubmitService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quiz")
@RequiredArgsConstructor
public class QuizController {

    private final QuizGenerateService quizGenerateService;
    private final QuizSubmitService quizSubmitService;
    private final QuizSolutionService quizSolutionService;
    private final QuizHistoryService quizHistoryService;
    private final UsersRepo usersRepo;

    private Users getUser(){
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Users users = usersRepo.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
        return users;
    }

    @PostMapping("/generate")
    public ResponseEntity<QuizResponse> generate(@RequestBody GenerateQuizRequest request) {
        Users user = getUser();
        QuizSession quizSession = quizGenerateService.generateQuiz(user.getId(), request);

        List<Question> questions = quizGenerateService.getQuestionBySessionId(quizSession.getId());

        QuizResponse quizResponse = QuizResponse.builder()
                .quizSessionId(quizSession.getId())
                .QuestionCount(quizSession.getQuestionCount())
                .startedAt(quizSession.getCreatedAt())
                .TimeLimitSeconds(quizSession.getTimeLimitSeconds())
                .questions(
                        questions.stream().map(q -> QuizResponse.QuestionDto.builder()
                                .id(q.getId())
                                .topic(q.getTopic())
                                .questionText(q.getQuestionText())
                                .options(
                                        q.getOptions().stream().map(
                                                o -> QuizResponse.OptionDto.builder()
                                                        .text(o.getText())
                                                        .idx(o.getIdx())
                                                        .build()
                                        ).toList()
                                ).build()
                        ).toList()
                ).build();

        return ResponseEntity.ok(quizResponse);
    }

    @PostMapping("/{quizSessionId}/submit")
    public ResponseEntity<SubmitQuizResponse> submit(@PathVariable Long quizSessionId, @RequestBody SubmitQuizRequest request) {
        Users user = getUser();

        return ResponseEntity.ok(quizSubmitService.submit(quizSessionId, user.getId(), request));
    }

    @GetMapping("/{quizSessionId}/solutions")
    public ResponseEntity<SolutionResponse> solutions(
            @PathVariable Long quizSessionId
    ) {

        Users user = getUser();

        return ResponseEntity.ok(quizSolutionService.getSolutions(quizSessionId, user.getId()));
    }

    @GetMapping("/history")
    public ResponseEntity<QuizHistoryResponse> history() {
        Users user = getUser();
        return ResponseEntity.ok(quizHistoryService.history(user.getId()));
    }

}
