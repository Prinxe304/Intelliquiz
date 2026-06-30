package com.aiquizs.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QuizResponse {

    private Long quizSessionId;
    private int QuestionCount;
    private LocalDateTime startedAt;
    private Long TimeLimitSeconds;
    private List<QuestionDto> questions;

    @Builder
    @Data
    public static class QuestionDto{

        private Long id;
        private String topic;
        private String questionText;
        private List<OptionDto> options;
        private Integer correctIndex;   // OPTIONAL: don’t send in real quiz
        private String explanation;     // OPTIONAL: send only when user clicks “solution”

    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class OptionDto{
        private int idx;
        private String text;
    }

}
