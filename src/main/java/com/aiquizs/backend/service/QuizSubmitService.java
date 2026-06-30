package com.aiquizs.backend.service;

import com.aiquizs.backend.dto.QuizResponse;
import com.aiquizs.backend.dto.SubmitQuizRequest;
import com.aiquizs.backend.dto.SubmitQuizResponse;
import com.aiquizs.backend.entity.Question;
import com.aiquizs.backend.entity.QuizSession;
import com.aiquizs.backend.entity.UserAnswer;
import com.aiquizs.backend.repo.QuestionRepo;
import com.aiquizs.backend.repo.QuizSessionRepo;
import com.aiquizs.backend.repo.UserAnswerRepo;
import lombok.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Data
@RequiredArgsConstructor
@Builder
public class QuizSubmitService {

    private final QuestionRepo questionRepo;
    private final QuizSessionRepo quizSessionRepo;
    private final UserAnswerRepo userAnswerRepo;

    @Transactional
    public SubmitQuizResponse submit(Long quizSessionId , Long userId , SubmitQuizRequest request){
        QuizSession quizSession = quizSessionRepo.findById(quizSessionId).orElseThrow(() ->
                new RuntimeException("Quiz Session Not Found"));

        if(!quizSession.getUsers().getId().equals(userId)){
            throw new RuntimeException("User Not Found");
        }

        if(quizSession.isSubmitted() || userAnswerRepo.countByQuizSessionId(quizSessionId) > 0){
            throw new RuntimeException("Quiz Session already Submitted");
        }

        boolean timeOver = false;
        if (quizSession.getTimeLimitSeconds() != null && quizSession.getCreatedAt() != null) {
            LocalDateTime deadline = quizSession.getCreatedAt().plusSeconds(quizSession.getTimeLimitSeconds());
            if (LocalDateTime.now().isAfter(deadline)) {
                throw new RuntimeException("Time is over. Exam closed.");
            }
        }

        Map<Long, Integer> answer = request.getAnswers();
        List<Question> questions = questionRepo.findByQuizSessionId(quizSessionId);

        List<UserAnswer> toSave = new ArrayList<>();

        int score = 0;
        int attempts = 0;

        for(Question question : questions){
            Integer selected = answer.get(question.getId());

            if(selected != null){
                attempts++;
                boolean correct = selected == question.getCorrectIndex();
                if(correct){
                    score++;
                }

                toSave.add(UserAnswer.builder()
                                .quizSession(quizSession)
                                .question(question)
                                .selectedIndex(selected)
                                .correct(correct)
                                .build());


            }

        }

        userAnswerRepo.saveAll(toSave);

        quizSession.setSubmittedAt(LocalDateTime.now());
        if (quizSession.getSubmittedAt() != null && quizSession.getSubmittedAt() != null) {
            long duration = Duration.between(quizSession.getCreatedAt(), quizSession.getSubmittedAt()).toSeconds();
            if (quizSession.getTimeLimitSeconds() != null) {
                duration = Math.min(duration, quizSession.getTimeLimitSeconds()); // cap
            }
            quizSession.setDurationSeconds(Math.max(0, duration));
        }
        quizSession.setScore(score);
        quizSession.setSubmitted(true);
        quizSession.setTotalAttemptedQuestions(attempts);
        quizSessionRepo.save(quizSession);


        return SubmitQuizResponse.builder()
                .quizSessionId(quizSessionId)
                .score(score)
                .totalAttemptedQuestions(attempts)
                .build();
    }

}
