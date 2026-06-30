package com.aiquizs.backend.service;

import com.aiquizs.backend.entity.Attempt;
import com.aiquizs.backend.entity.Users;
import com.aiquizs.backend.repo.AttemptRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class QuizLimitService {

    private final AttemptRepo attemptRepo;

    public int getMaxQuestions(Users users){
        return users.isPremium() ? 30 : 10;
    }

    public int getRemainingAttempts(Users users){
        if(users.isPremium()){
            return Integer.MAX_VALUE;
        }
        long count = attemptRepo.countByUsersId(users.getId());
        return (int) Math.max(0 , (5 - count));
    }

    public void consumeAttemptsIfFreeUser(Users users){
        if(users.isPremium()){return;}

        long count = attemptRepo.countByUsersId(users.getId());
        if(count >= 5){
             throw new RuntimeException("No Attempts Left");
        }

        Attempt attempt = Attempt.builder()
                .users(users)
                .build();

        attemptRepo.save(attempt);

    }

    public int normalizeQuestionCount(Users users , int requestQuestion){
        int max =  getMaxQuestions(users);
        if(requestQuestion <= 0){return 1;}
        return Math.min(max, requestQuestion);
    }


}
