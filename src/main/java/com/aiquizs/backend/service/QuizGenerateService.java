package com.aiquizs.backend.service;


import com.aiquizs.backend.dto.AiQuestion;
import com.aiquizs.backend.dto.GenerateQuizRequest;
import com.aiquizs.backend.dto.QuizResponse;
import com.aiquizs.backend.entity.*;
import com.aiquizs.backend.repo.AttemptRepo;
import com.aiquizs.backend.repo.QuestionRepo;
import com.aiquizs.backend.repo.QuizSessionRepo;
import com.aiquizs.backend.repo.UsersRepo;
import jakarta.transaction.Transactional;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Data
@RequiredArgsConstructor
@Builder
public class QuizGenerateService {

    private final UsersRepo usersRepo;
    private final AttemptRepo attemptRepo;
    private final QuestionRepo questionRepo;
    private final QuizSessionRepo quizSessionRepo;
    private final AiQuizGenerator aiQuizGenerator;

    @Transactional
    public QuizSession generateQuiz(Long userId ,GenerateQuizRequest request){

        Users users = usersRepo.lockById(userId);

        if (!users.isPremium()){
            long used = attemptRepo.countByUsersId(userId);
            if (used >= 5){
                throw new RuntimeException("user need to be premium");
            }
            attemptRepo.save(Attempt.builder().users(users).build());
        }


        int max = users.isPremium() ? 30 : 10;
        int count = request.getQuestionCount() <= 0 ? 1 : Math.min(request.getQuestionCount(), max);

        Long limitSeconds = request.getTimeLimitSeconds(); // can be null
// (optional validation)
        if (limitSeconds != null && (limitSeconds < 60 || limitSeconds > 7200)) {
            throw new RuntimeException("timeLimitSeconds must be between 60 and 7200");
        }



        QuizSession quizSession = QuizSession.builder()
                .users(users)
                .difficulty(request.getDifficulty() == null ? Difficulty.EASY : request.getDifficulty())
                .questionCount(count)
                .totalAttemptedQuestions(count)
                .timeLimitSeconds(limitSeconds)
                .createdAt(LocalDateTime.now())
                .topicsCsv(request.getTopics() == null ? null : String.join(",", request.getTopics()))
                .build();

        quizSession = quizSessionRepo.save(quizSession);

        List<AiQuestion> aiQuestions;
        try{
            aiQuestions = aiQuizGenerator.generate(request.getTopics() , quizSession.getDifficulty() , count);
        }catch (Exception e){
            throw new RuntimeException("AI generation failed: " + e.getMessage());
        }

        if(aiQuestions == null || aiQuestions.isEmpty()){
            throw new RuntimeException("AI generation failed");
        }

        List<Question> questions = new ArrayList<>();

        int limit = Math.min(aiQuestions.size(), count);
        for (int i = 0; i < limit; i++) {
            AiQuestion aq = aiQuestions.get(i);

            if (aq.getOptions() == null || aq.getOptions().size() != 4) {
                throw new RuntimeException("AI options must be exactly 4");
            }
            if (aq.getCorrectIndex() < 0 || aq.getCorrectIndex() > 3) {
                throw new RuntimeException("AI correctIndex must be 0..3");
            }

            Question question = Question.builder()
                    .quizSession(quizSession)
                    .questionText(aq.getQuestionText())
                    .correctIndex(aq.getCorrectIndex())
                    .topic(aq.getTopic() == null ? "Arithmetic" : aq.getTopic())
                    .explanation(aq.getExplanation())
                    .build();

            List<Option> options = new ArrayList<>();
            options.add(Option.builder().question(question).idx(0).text(aq.getOptions().get(0)).build());
            options.add(Option.builder().question(question).idx(1).text(aq.getOptions().get(1)).build());
            options.add(Option.builder().question(question).idx(2).text(aq.getOptions().get(2)).build());
            options.add(Option.builder().question(question).idx(3).text(aq.getOptions().get(3)).build());
            question.setOptions(options);

            questions.add(question);
        }

        questionRepo.saveAll(questions);
        return quizSession;
    }

    public List<Question> getQuestionBySessionId(Long sessionId){
        return questionRepo.findByQuizSessionId(sessionId);
    }


}
