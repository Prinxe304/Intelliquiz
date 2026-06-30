package com.aiquizs.backend.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class SolutionResponse {
    private Long quizSessionId;
    private int score;
    private int totalQuestions;
    private List<QuestionSolutionDto> questions;

    @Data
    @Builder
    public static class QuestionSolutionDto {
        private Long id;
        private String topic;
        private String questionText;
        private List<OptionDto> options;
        private int correctIndex;
        private String explanation;
        private Integer selectedIndex;
        private boolean correct;

    }

    @Data
    @Builder
    public static class OptionDto {
        private int idx;
        private String text;
    }
}
