package com.aiquizs.backend.service;

import com.aiquizs.backend.dto.QuizHistoryResponse;
import com.aiquizs.backend.entity.QuizSession;
import com.aiquizs.backend.repo.QuizSessionRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QuizHistoryService {

    private final QuizSessionRepo quizSessionRepo;

    public QuizHistoryResponse history(Long userId) {
        List<QuizSession> sessions = quizSessionRepo.findByUsersIdOrderByCreatedAtDesc(userId);

        return QuizHistoryResponse.builder()
                .sessions(
                        sessions.stream()
                                .map(s -> QuizHistoryResponse.Item.builder()
                                        .quizSessionId(s.getId())
                                        .createdAt(s.getCreatedAt())
                                        .submitted(s.isSubmitted())
                                        .score(s.getScore())
                                        .questionCount(s.getQuestionCount())
                                        .duration(s.getDurationSeconds())
                                        .totalAttemptedQuestions(s.getTotalAttemptedQuestions())
                                        .build()
                                )
                                .toList()
                )
                .build();
    }
}

