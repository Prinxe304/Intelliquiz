package com.aiquizs.backend.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class QuizHistoryResponse {

    private List<Item> sessions;

    @Data
    @Builder
    public static class Item {
        private Long quizSessionId;
        private LocalDateTime createdAt;
        private boolean submitted;
        private int score;
        private int questionCount;
        private Long duration;
        private int totalAttemptedQuestions;
    }
}

