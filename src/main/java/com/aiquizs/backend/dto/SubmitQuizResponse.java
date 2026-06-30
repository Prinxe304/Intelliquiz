package com.aiquizs.backend.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SubmitQuizResponse {

    private Long quizSessionId;
    private int score;
    private int totalAttemptedQuestions;

}
